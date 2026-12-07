# Especificaciones (SDD)

Este proyecto se desarrolló con **Spec-Driven Development**: primero se escribe la especificación y después el código.
El orden de lectura es:

1. [`01-especificacion.md`](01-especificacion.md): **qué** hace el sistema. Incluye historias de usuario (HU), criterios de aceptación (CA) y requisitos no funcionales (RNF).
2. [`02-plan-tecnico.md`](02-plan-tecnico.md): **cómo** se construye. Incluye tecnologías, arquitectura, modelo de datos y contratos de las API.
3. [`03-tareas.md`](03-tareas.md): el plan dividido en tareas, cada una enlazada al requisito que cumple.

Para agregar una funcionalidad nueva se sigue el mismo ciclo:

1. Escribir la HU y sus CA en `01`.
2. Actualizar el contrato en `02`.
3. Agregar las tareas en `03`.
4. Implementar.
5. Probar contra los CA.
