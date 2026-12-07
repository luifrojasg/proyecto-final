# 3. Tareas

> Fase 3 de SDD: el plan dividido en tareas pequeñas. Cada tarea dice qué requisito cumple.
> Marca `[x]` cuando la termines y la pruebes.

## Backend (Spring Boot)
- [x] T01 Crear proyecto Maven con Spring Web, Data JPA, Validation y MySQL — RNF-01
- [x] T02 Entidad `Producto` con validaciones — CA-01.2, CA-01.3
- [x] T03 Entidad `Pedido` relacionada con `Producto` — HU-03
- [x] T04 `ProductoController` con CRUD y búsqueda — HU-01, HU-02
- [x] T05 Bloquear eliminación de productos con pedidos (409) — CA-01.6
- [x] T06 `PedidoService`: validar stock, calcular total, descontar stock — CA-03.1, CA-03.2
- [x] T07 `NotificacionService` asíncrono que llama al Worker — HU-04, CA-04.3
- [x] T08 Alerta de stock bajo (< 5) en el correo — CA-04.2
- [x] T09 Endpoint `/api/resumen` — CA-05.2
- [x] T10 Configurar CORS — RNF-03
- [x] T11 Cargar 6 productos de ejemplo si la tabla está vacía
- [x] T12 Dockerfile para Railway — RNF-01

## Worker de correos (Cloudflare)
- [x] T13 Worker que recibe `POST /enviar` y llama a la API de Resend — HU-04
- [x] T14 Proteger con cabecera `x-api-key` — CA-04.4
- [x] T15 Configuración `wrangler.toml` — RNF-01

## Agente IA (CrewAI)
- [x] T16 Herramienta `consultar_inventario` — CA-06.2
- [x] T17 Herramienta `buscar_producto` — CA-06.3
- [x] T18 Herramienta `consultar_ventas` — CA-06.4
- [x] T19 Agente con instrucción de no inventar datos — CA-06.5
- [x] T20 API FastAPI `POST /chat` + Dockerfile — RNF-01

## Frontend
- [x] T21 Tabla de productos + buscador — CA-01.1, CA-02.1
- [x] T22 Formulario crear/editar producto con mensajes de error — CA-01.2 a CA-01.4
- [x] T23 Formulario de pedido — HU-03
- [x] T24 Lista de pedidos y tarjetas de resumen — HU-05
- [x] T25 Chat con el asistente — HU-06
- [x] T26 Mensaje claro si el backend no responde — RNF-05
- [x] T27 Configuración `wrangler.toml` para publicar con CLI — RNF-01

## Despliegue y pruebas (hacerlo ustedes)
- [x] T28 Desplegar MySQL + backend en Railway con CLI
- [x] T29 Desplegar Worker de correos con Wrangler y conectar el backend
- [x] T30 Desplegar agente en Railway con CLI
- [x] T31 Desplegar frontend con Wrangler
- [ ] T32 Probar cada criterio de aceptación en producción (ver checklist del README)

## URLs de producción
| Servicio | URL |
|---|---|
| Página (frontend) | https://tienda-frontend.luisacamila-tienda.workers.dev |
| Backend | https://backend-production-63e2fcf9.up.railway.app |
| Agente IA | https://agente-production-a0cc50a6.up.railway.app |
| Worker de correos | https://tienda-correos.luisacamila-tienda.workers.dev |
