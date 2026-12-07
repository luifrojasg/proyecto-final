// Pruebas unitarias de las funciones del frontend. Ejecutar con: npm test
const { test } = require("node:test");
const assert = require("node:assert/strict");
const { escapar, esStockBajo, totalPedido, formatoSencillo } = require("../public/utilidades.js");

// Spec 000
test("escapar convierte los caracteres especiales de HTML", () => {
  assert.equal(escapar('<b>"Ana" & \'Luisa\'</b>'), "&lt;b&gt;&quot;Ana&quot; &amp; &#39;Luisa&#39;&lt;/b&gt;");
  assert.equal(escapar(null), "");
});

// Spec 001 y 006
test("esStockBajo marca los productos con menos de 5 unidades", () => {
  assert.equal(esStockBajo(4), true);
  assert.equal(esStockBajo(0), true);
  assert.equal(esStockBajo(5), false);
  assert.equal(esStockBajo(40), false);
});

// Spec 002
test("totalPedido multiplica precio por cantidad", () => {
  assert.equal(totalPedido(45000, 3), 135000);
  assert.equal(totalPedido("550000.00", "1"), 550000);
});

test("totalPedido da 0 con cantidad vacía o inválida", () => {
  assert.equal(totalPedido(45000, ""), 0);
  assert.equal(totalPedido(45000, "abc"), 0);
  assert.equal(totalPedido(45000, -2), 0);
});

// Spec 004
test("formatoSencillo convierte negritas y viñetas de la respuesta del agente", () => {
  const html = formatoSencillo("Quedan **12 unidades**.\n* **Silla:** 2\n- Mouse: 25");
  assert.equal(html, "Quedan <b>12 unidades</b>.\n• <b>Silla:</b> 2\n• Mouse: 25");
});

test("formatoSencillo nunca deja pasar etiquetas HTML", () => {
  const html = formatoSencillo("<script>alert(1)</script> **ok**");
  assert.ok(!html.includes("<script>"));
  assert.ok(html.includes("&lt;script&gt;"));
  assert.ok(html.includes("<b>ok</b>"));
});
