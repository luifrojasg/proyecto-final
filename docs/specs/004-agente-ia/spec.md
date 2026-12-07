# 004 - Asistente con IA

## Objetivo
Que la dueña de la tienda pueda preguntar en lenguaje natural por el inventario y las ventas, y recibir respuestas con datos reales.

## Historias
- Como administradora, quiero escribir una pregunta y recibir una respuesta corta en español.
- Como administradora, quiero preguntas sugeridas para usar el asistente con un clic.
- Como administradora, quiero que el asistente nunca invente productos ni cifras.

## Criterios de aceptación
- [x] El agente tiene al menos 2 herramientas y cada una consulta el backend por HTTP (tiene 3).
- [x] Ante "¿Qué productos hay?" responde con los productos reales.
- [x] Ante "¿Cuántos teclados quedan?" responde con el stock real del teclado.
- [x] Ante "¿Cómo van las ventas?" responde con el total vendido y los pedidos reales.
- [x] Si una herramienta no encuentra nada o el backend no responde, el agente lo dice en vez de inventar.
- [x] La respuesta se ve en el chat de la página, con negritas y viñetas legibles.
- [x] Si el agente falla, el chat muestra el error en vez de quedarse cargando.
- [x] Hay pruebas unitarias de las herramientas y del formato del chat, y todas pasan.

## Fuera de alcance
- Que el agente cree, edite o borre datos (solo lee).
- Memoria entre conversaciones.
