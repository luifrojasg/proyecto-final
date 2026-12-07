"""
Spec 004: pruebas unitarias de las herramientas del agente.
No llaman al backend real ni a Gemini: se simula requests.get.
Ejecutar desde la carpeta agente/ con:  python -m unittest
"""
import os
import unittest
from unittest.mock import MagicMock, patch

import requests

import herramientas

PRODUCTOS = [
    {"id": 1, "nombre": "Teclado mecánico", "descripcion": "Switches rojos", "precio": 180000.0, "stock": 12},
    {"id": 6, "nombre": "Silla ergonómica", "descripcion": "Soporte lumbar", "precio": 550000.0, "stock": 2},
]
RESUMEN = {
    "totalProductos": 6,
    "unidadesEnStock": 89,
    "productosBajoStock": [{"id": 6, "nombre": "Silla ergonómica", "stock": 2}],
    "totalPedidos": 1,
    "ventasTotales": 550000.0,
}
PEDIDOS = [{
    "id": 1, "cantidad": 1, "total": 550000.0, "clienteNombre": "Ana", "fecha": "2026-12-06T22:19:00",
    "producto": {"nombre": "Silla ergonómica"},
}]


def respuesta(datos):
    simulada = MagicMock()
    simulada.json.return_value = datos
    simulada.raise_for_status.return_value = None
    return simulada


def backend_simulado(url, params=None, timeout=None):
    if url.endswith("/api/productos"):
        if params and params.get("buscar"):
            texto = params["buscar"].lower()
            return respuesta([p for p in PRODUCTOS if texto in p["nombre"].lower()])
        return respuesta(PRODUCTOS)
    if url.endswith("/api/resumen"):
        return respuesta(RESUMEN)
    if url.endswith("/api/pedidos"):
        return respuesta(PEDIDOS)
    raise AssertionError(f"URL inesperada: {url}")


@patch.dict(os.environ, {"BACKEND_URL": "https://backend.test"})
@patch("herramientas.requests.get", side_effect=backend_simulado)
class PruebasHerramientas(unittest.TestCase):

    def test_inventario_lista_todos_los_productos_con_precio(self, _get):
        texto = herramientas.inventario("todos")
        self.assertIn("Inventario (2 productos)", texto)
        self.assertIn("Teclado mecánico: $180.000, stock 12", texto)

    def test_inventario_bajo_muestra_solo_stock_menor_a_5(self, _get):
        texto = herramientas.inventario("bajo")
        self.assertIn("Silla ergonómica", texto)
        self.assertIn("STOCK BAJO", texto)
        self.assertNotIn("Teclado", texto)

    def test_buscar_vacio_pide_el_producto(self, get):
        self.assertEqual(herramientas.buscar("  "), "Debes indicar qué producto buscar.")
        get.assert_not_called()

    def test_buscar_encuentra_por_parte_del_nombre(self, get):
        texto = herramientas.buscar("tecl")
        self.assertIn("Teclado mecánico", texto)
        self.assertEqual(get.call_args.kwargs["params"], {"buscar": "tecl"})

    def test_buscar_sin_resultados_lo_dice(self, _get):
        self.assertIn("No se encontró ningún producto", herramientas.buscar("impresora"))

    def test_ventas_muestra_total_y_ultimos_pedidos(self, _get):
        texto = herramientas.ventas(5)
        self.assertIn("Total vendido: $550.000", texto)
        self.assertIn("Número de pedidos: 1", texto)
        self.assertIn("Stock bajo: Silla ergonómica (2)", texto)
        self.assertIn("#1 2026-12-06 22:19: 1 x Silla ergonómica", texto)

    def test_ventas_acepta_una_cantidad_invalida(self, _get):
        self.assertIn("Últimos 1 pedidos", herramientas.ventas("muchos"))


class PruebasErroresYConfiguracion(unittest.TestCase):

    @patch.dict(os.environ, {"BACKEND_URL": "https://backend.test"})
    @patch("herramientas.requests.get", side_effect=requests.ConnectionError("sin conexión"))
    def test_si_el_backend_no_responde_las_herramientas_lo_dicen(self, _get):
        self.assertIn("backend no disponible", herramientas.inventario("todos"))
        self.assertIn("backend no disponible", herramientas.buscar("teclado"))
        self.assertIn("backend no disponible", herramientas.ventas(3))

    @patch.dict(os.environ, {"BACKEND_URL": "backend-production.up.railway.app/"})
    def test_backend_url_sin_https_se_completa(self):
        self.assertEqual(herramientas._backend(), "https://backend-production.up.railway.app")


if __name__ == "__main__":
    unittest.main()
