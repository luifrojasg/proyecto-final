# 000 - Setup del proyecto

## Objetivo
Tener el backend, la base de datos y el frontend arrancando y comunicándose, antes de agregar funcionalidades.

## Historias
- Como desarrolladora, quiero levantar el backend con un comando y comprobar que responde.
- Como desarrolladora, quiero que el backend se conecte a la base de datos y cargue datos de ejemplo.
- Como usuaria, quiero ver en la página si el sistema está conectado o no.
- Como desarrolladora, quiero ejecutar las pruebas de cada parte con un comando.

## Criterios de aceptación
- [x] GET / del backend responde un JSON con "estado": "funcionando".
- [x] Si la tabla de productos está vacía al arrancar, se cargan 6 productos de ejemplo; si ya hay productos, no se cargan.
- [x] La página muestra el título "Tienda Tech" y el indicador "Backend conectado".
- [x] Si el backend no responde, la página muestra "Sin conexión con el backend" en vez de quedarse en blanco.
- [x] El backend acepta peticiones que vienen del dominio del frontend.
- [x] Los errores del backend llegan como JSON con un campo "message" legible.
- [ ] Cada parte tiene al menos una prueba unitaria y todas pasan.

## Fuera de alcance
- Productos, pedidos, correos y asistente (specs 001 a 004).
