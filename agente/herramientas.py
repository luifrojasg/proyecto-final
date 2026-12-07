"""
Funciones que consultan el backend de la tienda por HTTP (CA-06.1).
El agente las usa como herramientas; aquí no hay nada de IA, solo llamadas a la API.
"""
import os

import requests

TIEMPO_ESPERA = 20  # segundos


def _backend() -> str:
    url = os.getenv("BACKEND_URL", "http://localhost:8080").strip().rstrip("/")
    if not url.startswith("http"):
        url = "https://" + url
    return url


def _get(ruta: str, params: dict | None = None):
    respuesta = requests.get(f"{_backend()}{ruta}", params=params, timeout=TIEMPO_ESPERA)
    respuesta.raise_for_status()
    return respuesta.json()


def _pesos(valor) -> str:
    return "$" + f"{float(valor):,.0f}".replace(",", ".")


def _linea_producto(p: dict) -> str:
    alerta = " (STOCK BAJO)" if p["stock"] < 5 else ""
    return f"- [{p['id']}] {p['nombre']}: {_pesos(p['precio'])}, stock {p['stock']}{alerta}"


def inventario(criterio: str = "todos") -> str:
    """Lista los productos. criterio='bajo' muestra solo los que tienen menos de 5 unidades."""
    try:
        productos = _get("/api/productos")
    except requests.RequestException as error:
        return f"No se pudo consultar el inventario (backend no disponible): {error}"

    if criterio and criterio.strip().lower().startswith("bajo"):
        productos = [p for p in productos if p["stock"] < 5]
        if not productos:
            return "Ningún producto tiene stock bajo (todos tienen 5 unidades o más)."

    if not productos:
        return "La tienda no tiene productos registrados."
    return f"Inventario ({len(productos)} productos):\n" + "\n".join(_linea_producto(p) for p in productos)


def buscar(nombre: str) -> str:
    """Busca productos cuyo nombre contenga el texto dado."""
    texto = (nombre or "").strip()
    if not texto:
        return "Debes indicar qué producto buscar."
    try:
        productos = _get("/api/productos", {"buscar": texto})
    except requests.RequestException as error:
        return f"No se pudo buscar el producto (backend no disponible): {error}"

    if not productos:
        return f"No se encontró ningún producto que contenga '{texto}'."
    lineas = []
    for p in productos:
        descripcion = f" — {p['descripcion']}" if p.get("descripcion") else ""
        lineas.append(_linea_producto(p) + descripcion)
    return f"Resultados para '{texto}':\n" + "\n".join(lineas)


def ventas(cantidad_pedidos: int = 5) -> str:
    """Resumen de ventas y los pedidos más recientes."""
    try:
        resumen = _get("/api/resumen")
        pedidos = _get("/api/pedidos")
    except requests.RequestException as error:
        return f"No se pudo consultar las ventas (backend no disponible): {error}"

    try:
        cantidad = max(1, min(int(cantidad_pedidos), 20))
    except (TypeError, ValueError):
        cantidad = 5

    lineas = [
        f"Total vendido: {_pesos(resumen['ventasTotales'])}",
        f"Número de pedidos: {resumen['totalPedidos']}",
        f"Productos registrados: {resumen['totalProductos']} ({resumen['unidadesEnStock']} unidades en stock)",
    ]
    bajos = resumen.get("productosBajoStock") or []
    if bajos:
        lineas.append("Stock bajo: " + ", ".join(f"{b['nombre']} ({b['stock']})" for b in bajos))

    if pedidos:
        lineas.append(f"Últimos {min(cantidad, len(pedidos))} pedidos:")
        for pedido in pedidos[:cantidad]:
            lineas.append(
                f"- #{pedido['id']} {pedido['fecha'][:16].replace('T', ' ')}: "
                f"{pedido['cantidad']} x {pedido['producto']['nombre']} = {_pesos(pedido['total'])} "
                f"(cliente: {pedido['clienteNombre']})"
            )
    else:
        lineas.append("Todavía no hay pedidos.")
    return "\n".join(lineas)
