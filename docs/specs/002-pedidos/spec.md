# 002 - Pedidos y resumen de ventas

## Objetivo
Que los clientes puedan pedir productos sin vender más de lo que hay, y que la dueña vea cómo van las ventas.

## Historias
- Como cliente, quiero pedir un producto indicando la cantidad, mi nombre y mi correo.
- Como cliente, quiero ver el total antes de confirmar y un aviso cuando el pedido quede registrado.
- Como administradora, quiero ver los últimos pedidos, los más recientes primero.
- Como administradora, quiero un resumen con productos, unidades en stock, productos con stock bajo, número de pedidos y total vendido.

## Criterios de aceptación
- [x] Al elegir producto y cantidad, el formulario muestra el total (precio × cantidad).
- [x] Con stock suficiente, el pedido se guarda con su total y el stock del producto baja en esa cantidad.
- [x] Con stock insuficiente, el pedido se rechaza con "Stock insuficiente. Disponibles: N" y el stock no cambia.
- [x] Si la cantidad es menor que 1, el correo no es válido o falta el nombre, el pedido se rechaza con el motivo.
- [x] Después de pedir, el cliente ve "Pedido #N registrado" y el pedido aparece en "Últimos pedidos".
- [x] El resumen muestra los 5 datos y se actualiza después de cada pedido.
- [ ] Hay pruebas unitarias para crear un pedido, stock insuficiente, producto inexistente, validaciones y resumen, y todas pasan.

## Fuera de alcance
- Carrito con varios productos, pagos, cancelar o editar pedidos.
