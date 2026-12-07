# Plan 005

## Railway (CLI 5)
1. railway login → railway init (proyecto)
2. railway add --database mysql
3. railway add --service backend → railway variable set (referencias ${{MySQL.*}} y PORT=8080)
4. railway up backend --path-as-root --service backend (usa backend/Dockerfile) → railway domain --service backend --port 8080
5. railway variable set CORREO_WORKER_URL, CORREO_TOKEN, CORREO_ADMIN --service backend
6. railway add --service agente → variables BACKEND_URL, GEMINI_API_KEY, GEMINI_MODEL, PORT=8000
7. railway up agente --path-as-root --service agente → railway domain --service agente --port 8000

## Cloudflare (Wrangler 4)
1. cd worker-correos → npx wrangler login → npx wrangler deploy
2. npx wrangler secret put RESEND_API_KEY y API_TOKEN
3. Poner las URL de Railway en frontend/public/config.js → cd frontend → npx wrangler deploy

## Pruebas
- Esta spec no agrega lógica nueva. Antes de desplegar se ejecutan las pruebas unitarias de las specs 000 a 004.
- Pruebas de humo en producción (navegador o curl):
  - backend /api/productos devuelve 6 productos y /api/resumen responde
  - Worker GET / responde "funcionando"
  - agente GET / responde "funcionando" y POST /chat responde con datos reales
  - frontend muestra "Backend conectado"; un pedido real dispara el correo
