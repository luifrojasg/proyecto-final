// Funciones puras del frontend (sin DOM), para poder probarlas con `npm test`.
// En el navegador quedan disponibles como funciones globales; en Node se exportan.
(function (global) {
  const LIMITE_STOCK_BAJO = 5;

  /** Convierte caracteres especiales para que un texto nunca se interprete como HTML (spec 000). */
  function escapar(texto) {
    return String(texto ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  /** ¿El producto debe marcarse como "bajo"? (spec 001 y 006) */
  function esStockBajo(stock) {
    return Number(stock) < LIMITE_STOCK_BAJO;
  }

  /** Total de un pedido: precio × cantidad; con datos vacíos o inválidos da 0 (spec 002). */
  function totalPedido(precio, cantidad) {
    const total = Number(precio) * Number(cantidad);
    return Number.isFinite(total) && total > 0 ? total : 0;
  }

  /** Muestra el markdown básico que devuelve Gemini: **negrita** y viñetas, siempre escapando HTML (spec 004). */
  function formatoSencillo(texto) {
    return escapar(texto)
      .replace(/\*\*(.+?)\*\*/g, "<b>$1</b>")
      .replace(/^\s*[*-]\s+/gm, "• ");
  }

  const utilidades = { LIMITE_STOCK_BAJO, escapar, esStockBajo, totalPedido, formatoSencillo };

  if (typeof module !== "undefined" && module.exports) {
    module.exports = utilidades;
  } else {
    Object.assign(global, utilidades);
  }
})(this);
