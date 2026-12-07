# AGENTS.md

Tienda Tech: tienda web con inventario, pedidos, notificaciones por correo y asistente con IA.

## Documentación
- Producto: docs/product.md
- Stack: docs/tech-stack.md
- Arquitectura: docs/architecture.md
- Specs: docs/specs/NNN-nombre/ (spec.md, plan.md, tasks.md)

## Flujo de trabajo
1. No escribas código sin una spec aprobada.
2. Antes de programar, escribe plan.md (con su sección de Pruebas) y tasks.md en la carpeta de la spec.
3. Haz una task a la vez, con sus pruebas, y márcala con [x] solo si las pruebas pasan.
4. Si algo cambia a mitad de camino, corrige primero la spec y después el código.
5. Cada cambio nuevo va en una spec nueva numerada (la siguiente es la 008).

## Comandos
- Backend: cd backend && mvn spring-boot:run (puerto 8080, necesita MySQL)
- Pruebas backend: cd backend && mvn test
- Worker de correos: cd worker-correos && npx wrangler dev
- Pruebas Worker: cd worker-correos && npm test
- Agente: cd agente && uvicorn main:app --reload (puerto 8000)
- Pruebas agente: cd agente && python -m unittest
- Frontend: cd frontend && npx wrangler dev
- Pruebas frontend: cd frontend && npm test

## Despliegue (siempre por CLI)
- Backend: railway up backend --path-as-root --service backend
- Agente: railway up agente --path-as-root --service agente
- Worker: cd worker-correos && npx wrangler deploy
- Frontend: cd frontend && npx wrangler deploy

## Reglas
- Toda spec debe tener pruebas unitarias.
- No agregues dependencias sin preguntar.
- Código, nombres y docs en español.
- Las claves (Resend, Gemini, base de datos) van en variables de entorno, nunca en el repositorio.
