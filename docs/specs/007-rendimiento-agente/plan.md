# Plan 007

## Cambio
- Usar el modelo **gemini-3.5-flash-lite**: más liviano y rápido, pensado para tareas cortas y de alto volumen.
- En producción: `railway variable set 'GEMINI_MODEL=gemini-3.5-flash-lite' --service agente` (Railway reinicia solo).
- En el código: MODELO_POR_DEFECTO de agente/agente.py y agente/.env.example pasan a gemini-3.5-flash-lite.
- Si algún día este modelo falla, se puede volver con la misma variable a gemini-3.5-flash o gemini-3.1-flash-lite.

## Pruebas
- Las pruebas unitarias del agente (tests/test_herramientas.py) no dependen del modelo: deben seguir pasando.
- Prueba en producción: medir el tiempo de "¿Cuántos teclados quedan?" y "¿Cómo van las ventas?" y comparar la
  respuesta con /api/productos y /api/resumen.
