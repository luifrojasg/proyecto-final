// Frontend de la Tienda. JavaScript puro, sin frameworks.
const API = (window.CONFIG?.API_URL || "").replace(/\/+$/, "");
const AGENTE = (window.CONFIG?.AGENTE_URL || "").replace(/\/+$/, "");
const LIMITE_STOCK_BAJO = 5;

let productos = [];

const $ = (id) => document.getElementById(id);
const pesos = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 });
const fechaCorta = new Intl.DateTimeFormat("es-CO", { dateStyle: "medium", timeStyle: "short" });

function escapar(texto) {
  const div = document.createElement("div");
  div.textContent = texto ?? "";
  return div.innerHTML;
}

function avisar(texto, esError = false) {
  const aviso = $("aviso");
  aviso.textContent = texto;
  aviso.classList.toggle("error", esError);
  aviso.classList.remove("oculto");
  clearTimeout(avisar.temporizador);
  avisar.temporizador = setTimeout(() => aviso.classList.add("oculto"), 4500);
}

// Llama al backend y convierte los errores en mensajes legibles (RNF-05)
async function api(ruta, opciones = {}) {
  let respuesta;
  try {
    respuesta = await fetch(API + ruta, {
      ...opciones,
      headers: { "Content-Type": "application/json", ...(opciones.headers || {}) },
    });
  } catch {
    throw new Error("No hay conexión con el backend. Revisa API_URL en config.js o si el servidor está encendido.");
  }
  if (respuesta.status === 204) return null;
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    throw new Error(datos?.message || `Error ${respuesta.status}`);
  }
  return datos;
}

function marcarEstado(conectado) {
  const estado = $("estado");
  estado.textContent = conectado ? "● Backend conectado" : "● Sin conexión con el backend";
  estado.className = "estado " + (conectado ? "ok" : "error");
}

// ------------------------------------------------------------------ productos
async function cargarProductos() {
  const texto = $("buscar").value.trim();
  // La lista completa alimenta el formulario de pedido; la búsqueda la hace el backend (HU-02)
  const [todos, filtrados] = await Promise.all([
    api("/api/productos"),
    texto ? api(`/api/productos?buscar=${encodeURIComponent(texto)}`) : null,
  ]);
  productos = todos;
  llenarSelectProductos();
  pintarProductos(filtrados ?? todos, texto);
}

function pintarProductos(lista, texto) {
  const cuerpo = $("tabla-productos");
  if (!lista.length) {
    const mensaje = texto ? `No hay productos que coincidan con "${escapar(texto)}".` : "No hay productos todavía.";
    cuerpo.innerHTML = `<tr><td colspan="4" class="vacio">${mensaje}</td></tr>`;
    return;
  }
  cuerpo.innerHTML = lista
    .map((p) => {
      const bajo = p.stock < LIMITE_STOCK_BAJO;
      return `<tr>
        <td><b>${escapar(p.nombre)}</b>${p.descripcion ? `<small>${escapar(p.descripcion)}</small>` : ""}</td>
        <td>${pesos.format(p.precio)}</td>
        <td><span class="insignia ${bajo ? "bajo" : ""}">${p.stock}${bajo ? " · bajo" : ""}</span></td>
        <td class="acciones-fila">
          <button type="button" class="boton-mini" data-editar="${p.id}">Editar</button>
          <button type="button" class="boton-mini peligro" data-eliminar="${p.id}">Eliminar</button>
        </td>
      </tr>`;
    })
    .join("");
}

function llenarSelectProductos() {
  const select = $("pedido-producto");
  const seleccionado = select.value;
  select.innerHTML = productos
    .map((p) => `<option value="${p.id}" ${p.stock === 0 ? "disabled" : ""}>${escapar(p.nombre)} — ${pesos.format(p.precio)} (${p.stock} disp.)</option>`)
    .join("");
  if (productos.some((p) => String(p.id) === seleccionado)) select.value = seleccionado;
  actualizarTotalPedido();
}

function editarProducto(id) {
  const p = productos.find((x) => x.id === id);
  if (!p) return;
  $("producto-id").value = p.id;
  $("producto-nombre").value = p.nombre;
  $("producto-precio").value = p.precio;
  $("producto-stock").value = p.stock;
  $("producto-descripcion").value = p.descripcion || "";
  $("titulo-form-producto").textContent = `Editando: ${p.nombre}`;
  $("cancelar-edicion").classList.remove("oculto");
  $("producto-nombre").focus();
}

function limpiarFormProducto() {
  $("form-producto").reset();
  $("producto-id").value = "";
  $("titulo-form-producto").textContent = "Nuevo producto";
  $("cancelar-edicion").classList.add("oculto");
}

async function guardarProducto(evento) {
  evento.preventDefault();
  const id = $("producto-id").value;
  const cuerpo = {
    nombre: $("producto-nombre").value.trim(),
    descripcion: $("producto-descripcion").value.trim(),
    precio: $("producto-precio").value === "" ? null : Number($("producto-precio").value),
    stock: $("producto-stock").value === "" ? null : Number($("producto-stock").value),
  };
  const boton = evento.submitter;
  if (boton) boton.disabled = true;
  try {
    await api(id ? `/api/productos/${id}` : "/api/productos", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(cuerpo),
    });
    avisar(id ? "Producto actualizado" : "Producto creado");
    limpiarFormProducto();
    await recargar();
  } catch (error) {
    avisar(error.message, true);
  } finally {
    if (boton) boton.disabled = false;
  }
}

async function eliminarProducto(id) {
  const p = productos.find((x) => x.id === id);
  if (!confirm(`¿Eliminar "${p ? p.nombre : "este producto"}"?`)) return;
  try {
    await api(`/api/productos/${id}`, { method: "DELETE" });
    avisar("Producto eliminado");
    await recargar();
  } catch (error) {
    avisar(error.message, true);
  }
}

// ------------------------------------------------------------------ pedidos
function actualizarTotalPedido() {
  const p = productos.find((x) => String(x.id) === $("pedido-producto").value);
  const cantidad = Number($("pedido-cantidad").value) || 0;
  $("pedido-total").textContent = p ? `Total: ${pesos.format(p.precio * cantidad)}` : "Total: –";
}

async function hacerPedido(evento) {
  evento.preventDefault();
  const cuerpo = {
    productoId: Number($("pedido-producto").value) || null,
    cantidad: Number($("pedido-cantidad").value),
    clienteNombre: $("pedido-nombre").value.trim(),
    clienteCorreo: $("pedido-correo").value.trim(),
  };
  const boton = evento.submitter;
  if (boton) boton.disabled = true;
  try {
    const pedido = await api("/api/pedidos", { method: "POST", body: JSON.stringify(cuerpo) });
    avisar(`Pedido #${pedido.id} registrado. Se notificó al administrador por correo.`);
    $("pedido-cantidad").value = 1;
    await recargar();
  } catch (error) {
    avisar(error.message, true);
  } finally {
    if (boton) boton.disabled = false;
  }
}

async function cargarPedidos() {
  const pedidos = await api("/api/pedidos");
  const lista = $("lista-pedidos");
  if (!pedidos.length) {
    lista.innerHTML = `<li class="vacio">Todavía no hay pedidos.</li>`;
    return;
  }
  lista.innerHTML = pedidos
    .map(
      (p) => `<li>
        <b>#${p.id} · ${p.cantidad} × ${escapar(p.producto.nombre)} — ${pesos.format(p.total)}</b>
        <small>${escapar(p.clienteNombre)} · ${escapar(p.clienteCorreo)} · ${fechaCorta.format(new Date(p.fecha))}</small>
      </li>`
    )
    .join("");
}

async function cargarResumen() {
  const r = await api("/api/resumen");
  $("r-productos").textContent = r.totalProductos;
  $("r-unidades").textContent = r.unidadesEnStock;
  $("r-pedidos").textContent = r.totalPedidos;
  $("r-ventas").textContent = pesos.format(r.ventasTotales);
  const alerta = $("alerta-stock");
  if (r.productosBajoStock.length) {
    alerta.textContent = "⚠️ Stock bajo: " + r.productosBajoStock.map((p) => `${p.nombre} (${p.stock})`).join(", ");
    alerta.classList.remove("oculto");
  } else {
    alerta.classList.add("oculto");
  }
}

async function recargar() {
  try {
    await Promise.all([cargarProductos(), cargarPedidos(), cargarResumen()]);
    marcarEstado(true);
  } catch (error) {
    marcarEstado(false);
    $("tabla-productos").innerHTML = `<tr><td colspan="4" class="vacio">${escapar(error.message)}</td></tr>`;
    $("lista-pedidos").innerHTML = `<li class="vacio">${escapar(error.message)}</li>`;
  }
}

// ------------------------------------------------------------------ asistente IA
function agregarMensaje(texto, clase) {
  const chat = $("chat");
  const burbuja = document.createElement("div");
  burbuja.className = `mensaje ${clase}`;
  burbuja.textContent = texto;
  chat.appendChild(burbuja);
  chat.scrollTop = chat.scrollHeight;
  return burbuja;
}

// Convierte el markdown básico que devuelve Gemini (**negrita** y viñetas) en HTML seguro
function formatoSencillo(texto) {
  return escapar(texto)
    .replace(/\*\*(.+?)\*\*/g, "<b>$1</b>")
    .replace(/^\s*[*-]\s+/gm, "• ");
}

async function preguntar(pregunta) {
  pregunta = pregunta.trim();
  if (!pregunta) return;
  agregarMensaje(pregunta, "usuario");
  const pensando = agregarMensaje("Consultando la tienda…", "bot pensando");
  const entrada = $("chat-pregunta");
  entrada.value = "";
  entrada.disabled = true;
  try {
    const respuesta = await fetch(`${AGENTE}/chat`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ pregunta }),
    });
    const datos = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) throw new Error(datos.detail || `Error ${respuesta.status}`);
    pensando.className = "mensaje bot";
    pensando.innerHTML = formatoSencillo(datos.respuesta);
    recargar(); // por si el agente leyó datos nuevos
  } catch (error) {
    pensando.className = "mensaje bot error";
    pensando.textContent =
      error instanceof TypeError
        ? "No hay conexión con el agente. Revisa AGENTE_URL en config.js."
        : error.message;
  } finally {
    entrada.disabled = false;
    entrada.focus();
  }
}

// ------------------------------------------------------------------ eventos
let temporizadorBusqueda;
$("buscar").addEventListener("input", () => {
  clearTimeout(temporizadorBusqueda);
  temporizadorBusqueda = setTimeout(() => cargarProductos().catch((e) => avisar(e.message, true)), 300);
});

$("tabla-productos").addEventListener("click", (evento) => {
  const editar = evento.target.closest("[data-editar]");
  const eliminar = evento.target.closest("[data-eliminar]");
  if (editar) editarProducto(Number(editar.dataset.editar));
  if (eliminar) eliminarProducto(Number(eliminar.dataset.eliminar));
});

$("form-producto").addEventListener("submit", guardarProducto);
$("cancelar-edicion").addEventListener("click", limpiarFormProducto);
$("form-pedido").addEventListener("submit", hacerPedido);
$("pedido-producto").addEventListener("change", actualizarTotalPedido);
$("pedido-cantidad").addEventListener("input", actualizarTotalPedido);
$("form-chat").addEventListener("submit", (evento) => {
  evento.preventDefault();
  preguntar($("chat-pregunta").value);
});
document.querySelectorAll(".chip").forEach((chip) => chip.addEventListener("click", () => preguntar(chip.textContent)));

recargar();
