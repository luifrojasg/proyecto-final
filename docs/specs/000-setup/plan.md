# Plan 000

## Backend (backend/)
- Proyecto Maven con spring-boot-starter-parent 3.5.16, Java 21: web, data-jpa, validation, mysql-connector-j y starter-test.
- TiendaApplication con @SpringBootApplication y @EnableAsync.
- application.properties: puerto ${PORT:8080}, conexión con MYSQLHOST/MYSQLPORT/MYSQLDATABASE/MYSQLUSER/MYSQLPASSWORD,
  ddl-auto=update, server.error.include-message=always.
- controlador/InicioController: GET / → {servicio, estado: "funcionando", rutas}.
- config/DatosIniciales (CommandLineRunner): si count() == 0 guarda 6 productos.
- config/CorsConfig: /api/** con los orígenes de CORS_ORIGINS (por defecto *).
- controlador/ManejadorErrores (@RestControllerAdvice): validación → 400, ResponseStatusException → su código,
  JSON mal formado → 400; siempre {status, message}.

## Frontend (frontend/public/)
- index.html con encabezado "Tienda Tech" e indicador de estado.
- config.js con API_URL y AGENTE_URL.
- utilidades.js: funciones puras (escapar, etc.) que se pueden probar en Node.
- app.js: función api() que convierte errores de red en un mensaje claro; recargar() marca el estado.

## Pruebas
- Backend, InicioControllerTest: GET / devuelve estado "funcionando".
- Backend, DatosInicialesTest: con 0 productos guarda 6; con productos existentes no guarda nada.
- Backend, ManejadorErroresTest: ResponseStatusException 409 → status 409 y su mensaje.
- Frontend, test/utilidades.test.js: escapar() convierte <, >, & y comillas para evitar inyección de HTML.
