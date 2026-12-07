# 2. Plan técnico

> Fase 2 de SDD: **cómo** se construye lo que pide `01-especificacion.md`.

## 2.1 Tecnologías elegidas

| Parte | Tecnología | Dónde se despliega | Comando de despliegue |
|-------|-----------|--------------------|-----------------------|
| Backend | Java 21 + Spring Boot 3.5 (Web, JPA, Validation) | Railway | `railway up` |
| Base de datos | MySQL 8 | Railway | `railway add --database mysql` |
| Frontend | HTML + CSS + JavaScript (sin frameworks) | Cloudflare Workers (archivos estáticos) | `npx wrangler deploy` |
| Correos | Cloudflare Worker (serverless) + API de Resend | Cloudflare Workers | `npx wrangler deploy` |
| Agente IA | Python 3.12 + CrewAI + Gemini + FastAPI | Railway | `railway up` |

**Por qué estas:** Railway levanta Spring Boot y MySQL con pocos comandos y sin tarjeta de crédito; Cloudflare
Workers es el serverless visto en clase; Resend da 100 correos diarios gratis; Gemini tiene API gratuita; CrewAI es el
framework de agentes visto en clase.

## 2.2 Arquitectura

```mermaid
flowchart LR
    U[Navegador] -->|HTML/JS| F[Frontend<br/>Cloudflare]
    F -->|REST JSON| B[Backend Spring Boot<br/>Railway]
    F -->|POST /chat| A[Agente IA CrewAI<br/>Railway]
    A -->|herramientas HTTP| B
    A -->|LLM| G[Gemini API]
    B -->|JPA| D[(MySQL<br/>Railway)]
    B -->|POST + x-api-key| W[Worker correos<br/>Cloudflare]
    W -->|API| R[Resend]
    R -->|correo| M[Bandeja del admin]
```

## 2.3 Modelo de datos

**producto**: `id` (PK), `nombre` (texto, obligatorio), `descripcion` (texto), `precio` (decimal 12,2, ≥ 0), `stock` (entero, ≥ 0)

**pedido**: `id` (PK), `producto_id` (FK → producto), `cantidad` (entero ≥ 1), `cliente_nombre`, `cliente_correo`,
`total` (decimal 12,2), `fecha` (fecha y hora)

## 2.4 Contrato de la API del backend

Base: `https://<backend>.up.railway.app`

| Método | Ruta | Cuerpo | Respuesta | Cubre |
|--------|------|--------|-----------|-------|
| GET | `/api/productos?buscar=texto` | — | Lista de productos | HU-01, HU-02 |
| GET | `/api/productos/{id}` | — | Producto o 404 | HU-01 |
| POST | `/api/productos` | `{nombre, descripcion, precio, stock}` | 201 + producto | CA-01.2, CA-01.3 |
| PUT | `/api/productos/{id}` | igual que POST | Producto actualizado | CA-01.4 |
| DELETE | `/api/productos/{id}` | — | 204, o 409 si tiene pedidos | CA-01.5, CA-01.6 |
| GET | `/api/pedidos` | — | Últimos 20 pedidos, recientes primero | CA-05.1 |
| POST | `/api/pedidos` | `{productoId, cantidad, clienteNombre, clienteCorreo}` | 201 + pedido, o 400 | HU-03, HU-04 |
| GET | `/api/resumen` | — | `{totalProductos, unidadesEnStock, productosBajoStock[], totalPedidos, ventasTotales}` | CA-05.2 |

Los errores devuelven JSON con el campo `message` (por ejemplo `"Stock insuficiente. Disponibles: 2"`).

## 2.5 Contrato del Worker de correos

`POST https://tienda-correos.<cuenta>.workers.dev/enviar`

- Cabecera `x-api-key: <API_TOKEN>` (si no coincide → 401).
- Cuerpo: `{ "to": "correo", "subject": "asunto", "html": "<p>...</p>", "replyTo": "opcional" }`
- Respuesta: `200 {ok: true, id}` o error con `{ok: false, error}`.

El backend llama al Worker de forma **asíncrona** (`@Async`) para que un fallo del correo no tumbe el pedido (CA-04.3).

## 2.6 Contrato del agente

`POST https://<agente>.up.railway.app/chat` con `{ "pregunta": "texto" }` → `{ "respuesta": "texto" }`

Herramientas del agente (CA-06.1):

| Herramienta | Llama a | Para qué |
|-------------|---------|----------|
| `consultar_inventario` | `GET /api/productos` | Listar productos, precios y stock |
| `buscar_producto` | `GET /api/productos?buscar=` | Buscar un producto por nombre |
| `consultar_ventas` | `GET /api/resumen` y `GET /api/pedidos` | Total vendido, pedidos recientes, stock bajo |

## 2.7 Variables de entorno

| Servicio | Variable | Ejemplo |
|----------|----------|---------|
| backend | `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` | referencias a `${{MySQL.*}}` |
| backend | `CORREO_WORKER_URL` | `https://tienda-correos.xxx.workers.dev/enviar` |
| backend | `CORREO_TOKEN` | la misma clave que `API_TOKEN` del Worker |
| backend | `CORREO_ADMIN` | correo con el que se creó la cuenta de Resend |
| backend | `CORS_ORIGINS` | `*` o la URL del frontend |
| worker-correos | `RESEND_API_KEY`, `API_TOKEN` (secretos) | `re_...` |
| agente | `BACKEND_URL`, `GEMINI_API_KEY`, `GEMINI_MODEL` | `https://${{backend.RAILWAY_PUBLIC_DOMAIN}}` |

## 2.8 Decisiones

- **Sin carrito ni login** para mantener el alcance del trimestre.
- **Correo al administrador**: con el dominio de pruebas de Resend solo se puede enviar al correo dueño de la cuenta.
  Si más adelante se verifica un dominio propio, se puede notificar también al cliente.
- **`ddl-auto=update`**: Hibernate crea las tablas solo; no hace falta script SQL.
- **Datos de ejemplo**: si la tabla de productos está vacía al arrancar, se cargan 6 productos para la demo.
