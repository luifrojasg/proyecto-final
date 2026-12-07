# Arquitectura

```mermaid
flowchart LR
    U[Navegador] --> F[Frontend<br/>Cloudflare]
    F -->|REST /api| B[Backend Spring Boot<br/>Railway :8080]
    F -->|POST /chat| A[Agente CrewAI<br/>Railway :8000]
    A -->|herramientas HTTP| B
    A --> G[Gemini API]
    B -->|JPA| D[(MySQL<br/>Railway)]
    B -->|POST /enviar + x-api-key| W[Worker correos<br/>Cloudflare]
    W --> R[Resend] --> M[Correo de la administradora]
```

## Carpetas
- /backend: API REST en Spring Boot, rutas bajo /api, puerto 8080 (variable PORT en Railway)
  - modelo/: entidades Producto y Pedido · repositorio/: JPA · servicio/: reglas de negocio y correo
  - controlador/: endpoints y manejo de errores · config/: CORS y datos de ejemplo
- /worker-correos: Cloudflare Worker, recibe POST /enviar y llama a Resend
- /agente: FastAPI con POST /chat; agente.py (CrewAI) y herramientas.py (llamadas HTTP al backend)
- /frontend/public: index.html, styles.css, utilidades.js, app.js y config.js (URLs de producción)

## Cómo se comunican
- El frontend llama al backend (CORS habilitado con CORS_ORIGINS) y al agente (CORS abierto).
- Al crear un pedido, el backend llama al Worker de forma asíncrona (@Async): si el correo falla, el pedido igual se guarda.
- El agente nunca toca la base de datos: todo lo lee del backend por HTTP.

## URLs de producción
| Servicio | URL |
|---|---|
| Frontend | https://tienda-frontend.luisacamila-tienda.workers.dev |
| Backend | https://backend-production-63e2fcf9.up.railway.app |
| Agente IA | https://agente-production-a0cc50a6.up.railway.app |
| Worker de correos | https://tienda-correos.luisacamila-tienda.workers.dev |

## Variables de entorno
| Servicio | Variable | Para qué |
|---|---|---|
| backend | MYSQLHOST, MYSQLPORT, MYSQLDATABASE, MYSQLUSER, MYSQLPASSWORD | Conexión a MySQL (referencias a ${{MySQL.*}}) |
| backend | CORREO_WORKER_URL, CORREO_TOKEN, CORREO_ADMIN | URL del Worker, clave compartida y correo que recibe los avisos |
| backend | CORS_ORIGINS | Orígenes permitidos (por defecto *) |
| worker-correos | RESEND_API_KEY, API_TOKEN (secretos) | Clave de Resend y clave compartida con el backend |
| agente | BACKEND_URL, GEMINI_API_KEY, GEMINI_MODEL | URL del backend, clave y modelo de Gemini |
