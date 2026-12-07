# 007 - Respuestas rápidas del asistente

## Objetivo
Que el asistente responda en pocos segundos, también cuando varias personas lo usan seguido (por ejemplo durante la presentación).

## Contexto
El 6 de diciembre el asistente empezó a tardar más de 40 segundos y en el celular se quedaba en "Consultando la tienda…".
Cada pregunta hace 2 o 3 llamadas a Gemini y el modelo gemini-3.5-flash tiene un límite gratis por minuto bajo:
al hacer varias preguntas seguidas, Google ponía las siguientes en espera.

## Historias
- Como administradora, quiero que el asistente me responda en pocos segundos para usarlo en la demo sin esperas.

## Criterios de aceptación
- [x] "¿Cuántos teclados quedan?" se responde en menos de 10 segundos con el dato real (medido: 4,5 s).
- [x] "¿Cómo van las ventas?" se responde en menos de 10 segundos con el total real del backend (medido: 1,7 s; coincide con /api/resumen).
- [x] El agente sigue usando las mismas 3 herramientas y no inventa datos.
- [x] Las pruebas unitarias del agente siguen pasando.

## Fuera de alcance
- Pagar un plan de Gemini o cambiar de proveedor de IA.
