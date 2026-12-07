# 005 - Despliegue en internet por CLI

## Objetivo
Que todo el sistema funcione en internet y que cada despliegue se haga con comandos (CLI), sin usar paneles web.

## Historias
- Como equipo, queremos que cualquier persona pueda abrir la tienda desde su navegador o celular.
- Como equipo, queremos desplegar cada parte con un comando que se pueda repetir.
- Como equipo, queremos que las claves no queden en el repositorio.

## Criterios de aceptación
- [x] La base de datos MySQL, el backend y el agente están en Railway y se desplegaron con Railway CLI.
- [x] El Worker de correos y el frontend están en Cloudflare y se desplegaron con Wrangler CLI.
- [x] Las 4 URL de producción responden (ver docs/architecture.md).
- [x] El frontend en producción se conecta al backend y al agente.
- [x] Un pedido hecho en producción envía el correo real a la administradora.
- [x] Las claves de Resend, Gemini y MySQL están en variables de entorno o secretos, no en el repositorio.

## Fuera de alcance
- Dominio propio, despliegue automático desde GitHub (CI/CD).
