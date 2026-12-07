# 🛍️ Tienda Tech — Proyecto final del trimestre

Tienda en línea con inventario, pedidos, **notificaciones por correo** y un **asistente con IA**.
Desarrollada con **SDD (Spec-Driven Development)** siguiendo la guía de clase: [`AGENTS.md`](AGENTS.md) y la carpeta [`docs/`](docs/).

**Integrantes:** Luisa Fernanda Rojas González · María Camila Bonilla

**Página en producción:** https://tienda-frontend.luisacamila-tienda.workers.dev

| Requisito del proyecto | Cómo se cumple |
|---|---|
| Backend en Spring Boot con base de datos | `backend/`: Spring Boot 3.5 + MySQL |
| Frontend | `frontend/`: HTML, CSS y JavaScript |
| Todo desplegado usando CLI | Railway CLI (backend, MySQL, agente) y Wrangler CLI (Worker y frontend) |
| Serverless de Cloudflare que envía correos de notificación | `worker-correos/`: Worker + Resend; avisa cada pedido nuevo |
| Agente de IA con mínimo 2 herramientas que lee datos del backend | `agente/`: CrewAI + Gemini con 3 herramientas HTTP |
| Desarrollado con SDD | `AGENTS.md` + `docs/` (producto, stack, arquitectura) + `docs/specs/000` a `007`, cada una con spec, plan y tasks |
| Pruebas unitarias (regla de la guía SDD) | JUnit + Mockito (backend), node:test (Worker y frontend), unittest (agente) |

## Arquitectura

```mermaid
flowchart LR
    U[Navegador] --> F[Frontend<br/>Cloudflare]
    F -->|REST| B[Backend Spring Boot<br/>Railway]
    F -->|/chat| A[Agente CrewAI<br/>Railway]
    A -->|herramientas HTTP| B
    A --> G[Gemini]
    B --> D[(MySQL<br/>Railway)]
    B -->|nuevo pedido| W[Worker correos<br/>Cloudflare]
    W --> R[Resend] --> M[Correo del admin]
```

```
proyecto-final/
├── AGENTS.md         ← instrucciones para agentes de IA (CLAUDE.md apunta aquí)
├── docs/
│   ├── product.md        ← qué es la app y para quién
│   ├── tech-stack.md     ← tecnologías y versiones
│   ├── architecture.md   ← cómo se conectan las piezas, URLs y variables
│   └── specs/            ← una carpeta numerada por cambio: spec.md, plan.md, tasks.md
│       ├── 000-setup/
│       ├── 001-productos/
│       ├── 002-pedidos/
│       ├── 003-notificaciones-correo/
│       ├── 004-agente-ia/
│       ├── 005-despliegue-cli/
│       ├── 006-diseno-pastel-movil/
│       └── 007-rendimiento-agente/
├── backend/          ← API Spring Boot (productos, pedidos, resumen) + src/test
├── worker-correos/   ← Cloudflare Worker que envía los correos + test/
├── agente/           ← Agente de IA (CrewAI + Gemini + FastAPI) + tests/
└── frontend/         ← Página web (public/) + test/
```

## ✅ Pruebas unitarias

| Parte | Comando | Pruebas |
|---|---|---|
| Backend | `cd backend` y `mvn test` (o en IntelliJ: clic derecho en `src/test/java` → *Run 'All Tests'*) | 28 pruebas en 9 clases: validaciones, productos, pedidos, resumen, correo, errores, datos iniciales |
| Worker de correos | `cd worker-correos` y `npm test` | 8 pruebas: clave, validaciones, envío a Resend, error de Resend |
| Agente | `cd agente` y `python -m unittest` | 9 pruebas de las 3 herramientas, con el backend simulado |
| Frontend | `cd frontend` y `npm test` | 6 pruebas: escapar HTML, stock bajo, total del pedido, formato del chat |

---

# 🚀 Guía de despliegue paso a paso

Hazlo en este orden. Todos los comandos se escriben en la terminal de **VS Code** (PowerShell en Windows)
desde la carpeta del proyecto. **Copia los comandos tal cual**, incluidas las comillas simples `' '`.

## Paso 0 · Cuentas y programas

**Cuentas** (todas gratis):

| Cuenta | Enlace | Para qué |
|---|---|---|
| GitHub | https://github.com | El código |
| Railway | https://railway.com/login → *Continue with GitHub* | Backend, MySQL y agente |
| Cloudflare | https://dash.cloudflare.com/sign-up | Worker de correos y frontend |
| Resend | https://resend.com/signup | Envío de correos |
| Google AI Studio | https://aistudio.google.com/api-keys | Clave de Gemini para el agente |

**Claves que debes guardar en un bloc de notas** (nunca las subas a GitHub):

1. **Clave de Resend**: entra a https://resend.com/api-keys, haz clic en *Create API Key* y cópiala (empieza por `re_`).
2. **Clave de Gemini**: entra a https://aistudio.google.com/api-keys, haz clic en *Create API key* y cópiala (empieza por `AIza`).
3. **Clave del Worker**: invéntala tú, por ejemplo `tienda-clave-2026-xyz`. La usan el backend y el Worker para hablar entre ellos.
4. **Correo del administrador**: el **mismo** correo con el que creaste la cuenta de Resend. Ahí llegan las notificaciones.

**Programas:**

- Node.js LTS: https://nodejs.org (al terminar, cierra y vuelve a abrir VS Code)
- Git: https://git-scm.com

```powershell
npm install -g --allow-scripts=@railway/cli @railway/cli
railway --version
git clone https://github.com/luifrojasg/proyecto-final.git
cd proyecto-final
```

## Paso 1 · Base de datos y backend en Railway

```powershell
railway login
railway init
```
En `railway init`, elige tu workspace y ponle de nombre **tienda**.

```powershell
railway add --database mysql
railway add --service backend
railway variable set 'MYSQLHOST=${{MySQL.MYSQLHOST}}' 'MYSQLPORT=${{MySQL.MYSQLPORT}}' 'MYSQLDATABASE=${{MySQL.MYSQLDATABASE}}' 'MYSQLUSER=${{MySQL.MYSQLUSER}}' 'MYSQLPASSWORD=${{MySQL.MYSQLPASSWORD}}' 'PORT=8080' --service backend --skip-deploys
railway up backend --path-as-root --service backend
```

El último comando sube la carpeta `backend/` y muestra cómo compila (tarda de 3 a 5 minutos). Cuando veas
`Started TiendaApplication`, presiona `Ctrl + C`; el backend sigue encendido.

```powershell
railway domain --service backend --port 8080
```

Copia la URL que aparece (algo como `https://backend-production-xxxx.up.railway.app`) y ábrela en el navegador
agregando `/api/productos`. Deben salir 6 productos. ✅

## Paso 2 · Worker de correos en Cloudflare

```powershell
cd worker-correos
npm install
npx wrangler login
npx wrangler deploy
```

- `wrangler login` abre el navegador: acepta.
- Si `deploy` te pide crear un subdominio `workers.dev`, escribe uno (por ejemplo tu usuario).
- Copia la URL que muestra al final, por ejemplo `https://tienda-correos.tu-usuario.workers.dev`.

Ahora guarda los secretos (cada comando te pide pegar el valor y presionar Enter):

```powershell
npx wrangler secret put RESEND_API_KEY
npx wrangler secret put API_TOKEN
cd ..
```

En `RESEND_API_KEY` pega la clave de Resend. En `API_TOKEN` pega la clave del Worker que inventaste.

Conecta el backend con el Worker. Cambia los valores de ejemplo por los tuyos:

```powershell
railway variable set 'CORREO_WORKER_URL=https://tienda-correos.tu-usuario.workers.dev/enviar' 'CORREO_TOKEN=tienda-clave-2026-xyz' 'CORREO_ADMIN=tu-correo-de-resend@ejemplo.com' --service backend
```

Railway reinicia el backend solo para tomar las variables.

## Paso 3 · Agente de IA en Railway

```powershell
railway add --service agente
railway variable set 'BACKEND_URL=https://${{backend.RAILWAY_PUBLIC_DOMAIN}}' 'GEMINI_API_KEY=pega-tu-clave-de-gemini' 'GEMINI_MODEL=gemini-3.5-flash-lite' 'PORT=8000' --service agente --skip-deploys
railway up agente --path-as-root --service agente
```

Tarda unos minutos porque instala CrewAI. Cuando veas `Uvicorn running`, presiona `Ctrl + C`.

```powershell
railway domain --service agente --port 8000
```

Copia la URL del agente.

## Paso 4 · Frontend en Cloudflare

Abre `frontend/public/config.js` y pon tus dos URL de Railway, **sin barra al final**:

```js
window.CONFIG = {
  API_URL: "https://backend-production-xxxx.up.railway.app",
  AGENTE_URL: "https://agente-production-xxxx.up.railway.app",
};
```

Luego:

```powershell
cd frontend
npx wrangler deploy
cd ..
```

La URL que aparece (`https://tienda-frontend.tu-usuario.workers.dev`) es la página de la tienda. 🎉

## Paso 5 · Subir los cambios a GitHub

```powershell
git add .
git commit -m "Configurar URLs de producción"
git push
```

## Paso 6 · Probar todo (criterios de aceptación)

- [ ] La página muestra los productos y el indicador verde **Backend conectado**
- [ ] Buscar "tecl" deja solo el teclado
- [ ] Crear, editar y eliminar un producto nuevo
- [ ] Eliminar un producto que tiene pedidos muestra un error (no lo borra)
- [ ] Hacer un pedido: baja el stock, aparece en *Últimos pedidos* y **llega el correo** (revisa también spam)
- [ ] Pedir más unidades de las que hay muestra "Stock insuficiente"
- [ ] Pedir sillas hasta dejar menos de 5: el correo trae la alerta de stock bajo
- [ ] Asistente: "¿Qué productos hay?", "¿Cuántos teclados quedan?", "¿Cómo van las ventas?"

**Probar el Worker con Postman:** `POST https://tienda-correos.tu-usuario.workers.dev/enviar`,
cabecera `x-api-key: <tu clave del Worker>` y cuerpo JSON:
```json
{ "to": "tu-correo-de-resend@ejemplo.com", "subject": "Prueba", "html": "<h1>Hola desde el Worker</h1>" }
```

---

## 🛠️ Problemas comunes

| Problema | Solución |
|---|---|
| npm avisa `install scripts not yet covered by allowScripts` | Repite la instalación con `--allow-scripts=<paquete>`, por ejemplo `npm install -g --allow-scripts=@railway/cli @railway/cli` |
| `railway` o `npx` no se reconoce | Cierra y abre VS Code después de instalar Node.js |
| PowerShell dice "la ejecución de scripts está deshabilitada" | Ejecuta `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` y responde `S` |
| El backend se cae con `Communications link failure` | Revisa que el servicio de base de datos se llame `MySQL` en Railway (`railway status`) y repite el `railway variable set` del Paso 1 |
| Ver qué está pasando en Railway | `railway logs --service backend` o `railway logs --service agente` |
| No llega el correo | `CORREO_ADMIN` debe ser **el mismo correo de tu cuenta de Resend**. Revisa spam y `railway logs --service backend` |
| El agente responde error 429 | Se acabó la cuota gratis de Gemini por minuto. Espera un minuto o cambia el modelo (fila siguiente) |
| El agente dice que el modelo no existe | `railway variable set 'GEMINI_MODEL=gemini-3.1-flash-lite' --service agente` |
| La página dice "Sin conexión con el backend" | Revisa `config.js` (https y sin `/` al final) y vuelve a hacer `npx wrangler deploy` en `frontend/` |
| Cambié código y quiero volver a desplegar | Repite el `railway up ...` del servicio o el `npx wrangler deploy` de la carpeta |

## 💻 Correr en local (opcional)

```powershell
# Backend (necesita MySQL local con usuario root/root, o cambia las variables)
cd backend; mvn spring-boot:run

# Worker (crea worker-correos/.dev.vars copiando .dev.vars.example)
cd worker-correos; npx wrangler dev

# Agente (crea agente/.env copiando .env.example)
cd agente; pip install -r requirements.txt; uvicorn main:app --reload

# Prueba del agente en consola
python agente.py "¿Qué productos tienen poco stock?"
```

## 🎤 Guion para la presentación (5 minutos)

1. **SDD**: mostrar `AGENTS.md`, luego `docs/` y una spec completa, por ejemplo `docs/specs/003-notificaciones-correo/` (spec → plan con su sección de Pruebas → tasks marcadas). Correr `npm test` en `worker-correos` para mostrar las pruebas pasando.
2. **Frontend**: buscar, crear y editar un producto.
3. **Correo**: hacer un pedido y mostrar el correo que llega al instante.
4. **Agente IA**: preguntar "¿cómo van las ventas?" y explicar que el agente usó la herramienta `consultar_ventas`, que llama al backend.
5. **CLI**: mostrar los comandos `railway up` y `npx wrangler deploy` y el panel de Railway con los 3 servicios.

## 📡 API del backend

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/productos?buscar=` | Lista o busca productos |
| GET | `/api/productos/{id}` | Un producto |
| POST | `/api/productos` | Crear producto |
| PUT | `/api/productos/{id}` | Editar producto |
| DELETE | `/api/productos/{id}` | Eliminar (409 si tiene pedidos) |
| GET | `/api/pedidos` | Últimos 20 pedidos |
| POST | `/api/pedidos` | Crear pedido y enviar correo |
| GET | `/api/resumen` | Totales y productos con stock bajo |
