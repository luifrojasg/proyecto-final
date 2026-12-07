# 1. Especificación funcional — Tienda en línea

> Fase 1 de SDD (Spec-Driven Development): **qué** debe hacer el sistema y **cómo sabremos que funciona**.
> Aquí no se habla de tecnologías; eso va en `02-plan-tecnico.md`.

## 1.1 Problema

Una tienda pequeña lleva su inventario y sus pedidos en cuadernos y hojas sueltas. El dueño no sabe en tiempo real
qué productos se están agotando, se entera tarde de los pedidos nuevos y pierde tiempo respondiendo preguntas
como "¿cuántos teclados quedan?" o "¿cuánto vendimos hoy?".

## 1.2 Objetivo

Una aplicación web que permita administrar productos, registrar pedidos, avisar por correo cada vez que llega un
pedido y responder preguntas sobre la tienda mediante un asistente de inteligencia artificial.

## 1.3 Actores

| Actor | Descripción |
|-------|-------------|
| Administrador | Dueño de la tienda. Gestiona productos, revisa pedidos y recibe los correos. |
| Cliente | Persona que hace un pedido desde la página. |
| Asistente IA | Agente que consulta la información de la tienda para responder preguntas. |

## 1.4 Historias de usuario y criterios de aceptación

### HU-01 Gestionar productos
**Como** administrador **quiero** crear, ver, editar y eliminar productos **para** mantener el inventario al día.

- **CA-01.1** Dado que abro la página, cuando cargue, entonces veo la lista de productos con nombre, precio y stock.
- **CA-01.2** Dado el formulario de producto, cuando envío nombre, precio ≥ 0 y stock ≥ 0, entonces el producto queda guardado y aparece en la lista.
- **CA-01.3** Dado el formulario, cuando el nombre está vacío o el precio/stock es negativo, entonces el sistema rechaza el registro y muestra un mensaje.
- **CA-01.4** Dado un producto existente, cuando lo edito, entonces se guardan los nuevos valores.
- **CA-01.5** Dado un producto **sin** pedidos, cuando lo elimino, entonces desaparece de la lista.
- **CA-01.6** Dado un producto **con** pedidos, cuando intento eliminarlo, entonces el sistema no lo borra y explica el motivo.

### HU-02 Buscar productos
**Como** administrador **quiero** buscar productos por nombre **para** encontrarlos rápido.

- **CA-02.1** Dado el buscador, cuando escribo parte del nombre (sin importar mayúsculas), entonces veo solo los productos que coinciden.

### HU-03 Hacer un pedido
**Como** cliente **quiero** pedir un producto indicando cantidad, nombre y correo **para** comprarlo.

- **CA-03.1** Dado un producto con stock suficiente, cuando hago el pedido, entonces se guarda con su total (precio × cantidad) y el stock baja en esa cantidad.
- **CA-03.2** Dado un producto con stock insuficiente, cuando hago el pedido, entonces se rechaza con el mensaje "Stock insuficiente" y el stock no cambia.
- **CA-03.3** Dado un correo con formato inválido o una cantidad menor que 1, cuando hago el pedido, entonces se rechaza.

### HU-04 Notificación por correo
**Como** administrador **quiero** recibir un correo cada vez que llega un pedido **para** despacharlo a tiempo.

- **CA-04.1** Dado un pedido guardado, entonces el administrador recibe un correo con producto, cantidad, total y datos del cliente.
- **CA-04.2** Dado que, tras el pedido, el stock del producto queda por debajo de 5 unidades, entonces el correo incluye una alerta de stock bajo.
- **CA-04.3** Dado que el servicio de correo falla, entonces el pedido **igual** se guarda (el correo no bloquea la venta).
- **CA-04.4** El envío lo hace una función serverless independiente, protegida con una clave para que nadie más la use.

### HU-05 Ver pedidos y resumen
**Como** administrador **quiero** ver los últimos pedidos y un resumen de ventas **para** conocer el estado de la tienda.

- **CA-05.1** Dado que hay pedidos, cuando abro la sección de pedidos, entonces veo los más recientes primero.
- **CA-05.2** El resumen muestra: número de productos, unidades en stock, productos con stock bajo, número de pedidos y total vendido.

### HU-06 Asistente de IA
**Como** administrador **quiero** preguntarle en lenguaje natural a un asistente **para** obtener información sin buscarla a mano.

- **CA-06.1** El agente tiene **al menos 2 herramientas** y cada una consulta el backend por HTTP.
- **CA-06.2** Ante "¿qué productos hay?" el agente usa la herramienta de inventario y responde con datos reales.
- **CA-06.3** Ante "¿cuántos teclados quedan?" el agente usa la herramienta de búsqueda.
- **CA-06.4** Ante "¿cómo van las ventas?" el agente usa la herramienta de ventas y responde con el total vendido.
- **CA-06.5** El agente nunca inventa productos: si la herramienta no encuentra nada, lo dice.

## 1.5 Requisitos no funcionales

| ID | Requisito |
|----|-----------|
| RNF-01 | Todo el sistema está desplegado en internet; el despliegue se hace con **CLI** (Railway CLI y Wrangler). |
| RNF-02 | Las claves (Resend, Gemini, base de datos) viven en variables de entorno, **nunca** en el repositorio. |
| RNF-03 | El backend permite peticiones del frontend (CORS configurado). |
| RNF-04 | La interfaz está en español y funciona en computador y celular. |
| RNF-05 | Si el backend no responde, el frontend muestra un mensaje claro en vez de quedarse en blanco. |

## 1.6 Fuera de alcance

Pagos en línea, inicio de sesión de usuarios, carrito con varios productos por pedido.
