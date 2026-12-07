# Plan 004

## Herramientas (agente/herramientas.py, sin IA, solo HTTP)
- inventario(criterio): GET /api/productos; criterio "bajo" filtra stock < 5.
- buscar(nombre): GET /api/productos?buscar=nombre.
- ventas(cantidad_pedidos): GET /api/resumen y GET /api/pedidos; muestra total, pedidos, stock bajo y los últimos N pedidos.
- Todas devuelven texto; si el backend falla devuelven "No se pudo consultar ... (backend no disponible)".
- BACKEND_URL sin "https://" se completa automáticamente.

## Agente (agente/agente.py, CrewAI)
- 3 herramientas con @tool: consultar_inventario, buscar_producto, consultar_ventas. Cada una tiene al menos un
  parámetro (Gemini no acepta herramientas sin parámetros).
- LLM("gemini/" + GEMINI_MODEL) con GEMINI_API_KEY; sin temperature (los modelos Gemini 3.6+ no la aceptan).
- Agent con instrucción de no inventar datos; Task con la pregunta; Crew.kickoff(inputs={"pregunta": ...}).

## API (agente/main.py, FastAPI)
- GET / → estado; POST /chat {pregunta (1 a 500 caracteres)} → {respuesta}; si falla → 502 con detail.
- CORS abierto para que el frontend pueda llamarlo.

## Frontend
- Chat con 4 preguntas sugeridas, burbuja "Consultando la tienda…" y mensaje de error si falla.
- utilidades.formatoSencillo(texto): escapa HTML, convierte **texto** en negrita y "* " o "- " en viñetas.

## Pruebas
- Agente, tests/test_herramientas.py (unittest + mock de requests.get):
  - inventario("todos") lista los productos con su precio; inventario("bajo") solo los de stock < 5
  - buscar("") pide indicar el producto; buscar sin resultados lo dice
  - ventas() muestra el total vendido formateado y los últimos pedidos
  - si el backend no responde, cada herramienta devuelve el mensaje de error
  - BACKEND_URL sin esquema se completa con https://
- Frontend, test/utilidades.test.js: formatoSencillo convierte negritas y viñetas, y escapa <script>.
