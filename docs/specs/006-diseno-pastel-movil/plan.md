# Plan 006

## Estilos (frontend/public/styles.css)
- Variables CSS de la paleta: --rosado, --lavanda, --celeste, --menta y sus versiones suaves y fuertes.
- --degradado para encabezado y botones; texto principal #3f2a56 (morado oscuro) para buen contraste.
- Tarjetas del resumen con borde superior de un color distinto cada una; pedidos alternados celeste/rosado;
  chips del chat cada uno de un color.
- .insignia con white-space: nowrap.
- @media (max-width: 600px): se oculta el encabezado de la tabla y cada fila pasa a ser una tarjeta en rejilla
  (nombre arriba; precio y stock en una línea; botones Editar y Eliminar uno al lado del otro).

## HTML
- Ícono del encabezado 🛍️.

## Pruebas
- Frontend, test/utilidades.test.js: esStockBajo() decide cuándo se pinta la etiqueta "bajo" (límite 5).
- Revisión visual con capturas a 1280 px (computador) y 390 px (celular): sin textos cortados y sin cambios en computador.
