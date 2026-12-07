# Plan 003

## Worker (worker-correos/src/index.js)
- GET → {estado: "funcionando"} para comprobar que está vivo.
- POST /enviar con {to, subject, html, replyTo?}:
  1. Si API_TOKEN existe y la cabecera x-api-key no coincide → 401.
  2. Si falta RESEND_API_KEY → 500.
  3. Cuerpo no JSON → 400; "to" sin formato de correo → 400; falta subject o html → 400.
  4. POST a https://api.resend.com/emails con remitente FROM_EMAIL (onboarding@resend.dev).
  5. Si Resend responde error → 502 con su mensaje; si no → 200 {ok: true, id}.
- wrangler.toml con FROM_EMAIL; secretos RESEND_API_KEY y API_TOKEN con `wrangler secret put`.

## Backend (servicio/NotificacionService)
- Recibe por constructor CORREO_WORKER_URL, CORREO_TOKEN y CORREO_ADMIN.
- notificarPedido(pedido) con @Async: si falta la URL o el correo admin solo registra un aviso; si no, POST al Worker
  con RestClient. Cualquier error se registra en el log y no se propaga.
- construirHtml(pedido): tabla con los datos, alerta si stock < 5, textos escapados con escapar().

## Pruebas
- Worker, test/index.test.js (node:test, fetch simulado):
  - GET responde estado funcionando
  - sin clave → 401; correo inválido → 400; JSON inválido → 400; ruta desconocida → 404
  - petición correcta → 200 y llama a Resend con Authorization, from, to, subject y reply_to
  - Resend responde 403 → 502 con el mensaje de Resend
- Backend, NotificacionServiceTest:
  - construirHtml con stock 2 incluye "Stock bajo"; con stock 10 no
  - un nombre con <script> aparece escapado (&lt;script&gt;)
  - notificarPedido sin URL configurada no lanza excepción
