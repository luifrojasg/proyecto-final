# Plan 002

## Datos
- Entidad modelo/Pedido (tabla pedido): id, producto (ManyToOne, EAGER), cantidad, cliente_nombre, cliente_correo,
  total (BigDecimal 12,2), fecha (se asigna en @PrePersist).
- dto/PedidoRequest (record): productoId, cantidad ≥ 1, clienteNombre obligatorio, clienteCorreo con @Email.
- dto/ResumenResponse (record): totalProductos, unidadesEnStock, productosBajoStock[], totalPedidos, ventasTotales.
- PedidoRepository: findTop20ByOrderByFechaDesc(), existsByProductoId(id), sumarVentas().

## Lógica (servicio/PedidoService.crear, @Transactional)
1. Buscar el producto → 404 "El producto no existe".
2. Si stock < cantidad → 400 "Stock insuficiente. Disponibles: N".
3. Descontar stock, calcular total = precio × cantidad, guardar el pedido.
4. Llamar a NotificacionService.notificarPedido (spec 003).

## API (controlador/PedidoController)
- GET /api/pedidos → últimos 20
- POST /api/pedidos → 201 con el pedido
- GET /api/resumen → ResumenResponse; si no hay datos, unidades y ventas en 0 (no null)

## Frontend
- Formulario de pedido con total en vivo (utilidades.totalPedido), lista de pedidos y 4 tarjetas de resumen + alerta de stock bajo.

## Pruebas
- Backend, PedidoServiceTest (Mockito):
  - pedido válido: total correcto, stock descontado, se guarda y se llama a notificarPedido
  - stock insuficiente: 400, no guarda y no notifica
  - producto inexistente: 404
- Backend, PedidoRequestValidacionTest: correo inválido, cantidad 0 y nombre vacío dan error; un pedido correcto no.
- Backend, PedidoControllerTest: resumen sin datos devuelve 0 en unidades y ventas; con datos devuelve los totales y la lista de stock bajo.
- Frontend, test/utilidades.test.js: totalPedido(45000, 3) = 135000 y con cantidad vacía da 0.
