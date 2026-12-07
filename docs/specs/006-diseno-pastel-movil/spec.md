# 006 - Diseño pastel y vista para celular

## Objetivo
Darle a la tienda una identidad visual armoniosa en tonos pastel y que se lea bien en el celular.

## Historias
- Como dueña de la tienda, quiero una página con colores rosado claro, lavanda y azul celeste que combinen entre sí.
- Como usuaria en el celular, quiero ver cada producto completo, sin textos cortados.

## Criterios de aceptación
- [x] El encabezado y los botones usan un degradado rosado → lavanda → celeste.
- [x] Las tarjetas del resumen, las etiquetas, los pedidos y el chat usan la misma paleta.
- [x] El texto se lee bien: texto oscuro sobre fondos pastel.
- [x] En pantallas de hasta 600 px cada producto se muestra como una tarjeta con nombre, precio, stock y botones grandes.
- [x] La etiqueta de stock ("3 · bajo") nunca se parte en dos líneas.
- [x] En el computador la tabla de productos se ve igual que antes.
- [ ] La versión para celular está publicada en producción (falta `npx wrangler deploy` en frontend/).

## Fuera de alcance
- Modo oscuro, cambiar la estructura de la página.
