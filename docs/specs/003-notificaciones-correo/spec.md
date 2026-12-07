# 003 - Notificaciones por correo

## Objetivo
Que la dueña de la tienda se entere al instante de cada pedido y de los productos que se están agotando.

## Historias
- Como administradora, quiero recibir un correo cada vez que llega un pedido.
- Como administradora, quiero que el correo me avise si el producto quedó con poco stock.
- Como equipo, queremos que el envío lo haga una función serverless de Cloudflare protegida con una clave.

## Criterios de aceptación
- [x] Al guardarse un pedido, la administradora recibe un correo con producto, cantidad, total, datos del cliente y stock restante.
- [x] Si el stock restante es menor que 5, el correo incluye una alerta de stock bajo.
- [x] Si el servicio de correo falla, el pedido igual queda guardado.
- [x] El Worker rechaza con 401 las peticiones sin la clave x-api-key correcta.
- [x] El Worker rechaza con 400 un destinatario inválido o un cuerpo que no sea JSON.
- [x] Los datos que escribe el cliente no pueden inyectar HTML en el correo.
- [x] Hay pruebas unitarias del Worker y todas pasan.
- [ ] Hay pruebas unitarias del armado del correo en el backend y pasan (correr mvn test).

## Fuera de alcance
- Correo de confirmación al cliente (requiere un dominio propio verificado en Resend).
- Plantillas de correo personalizables.
