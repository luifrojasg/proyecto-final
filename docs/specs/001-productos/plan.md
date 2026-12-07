# Plan 001

## Datos
- Entidad modelo/Producto (tabla producto): id, nombre (obligatorio, máx. 120), descripcion (máx. 500),
  precio (BigDecimal 12,2, ≥ 0), stock (Integer, ≥ 0). Validaciones con jakarta.validation.
- ProductoRepository: findAllByOrderByNombreAsc(), findByNombreContainingIgnoreCaseOrderByNombreAsc(texto),
  findByStockLessThanOrderByStockAsc(limite), sumarStock().

## API (controlador/ProductoController)
- GET /api/productos?buscar= → lista completa o búsqueda
- GET /api/productos/{id} → 404 si no existe
- POST /api/productos → 201; ignora el id que venga en el cuerpo; 400 si no pasa la validación
- PUT /api/productos/{id} → 404 si no existe
- DELETE /api/productos/{id} → 204; 409 si PedidoRepository.existsByProductoId(id)

## Frontend
- Tabla de productos con botones Editar y Eliminar; formulario que sirve para crear y editar.
- Buscador con espera de 300 ms; la búsqueda la hace el backend.
- utilidades.js: esStockBajo(stock) para la etiqueta "bajo" (límite 5).

## Pruebas
- Backend, ProductoValidacionTest: nombre vacío, precio negativo y stock negativo dan error; un producto correcto no.
- Backend, ProductoControllerTest (Mockito):
  - listar sin texto usa findAllByOrderByNombreAsc; con texto usa la búsqueda
  - obtener un id inexistente lanza 404
  - crear pone el id en null antes de guardar
  - eliminar un producto con pedidos lanza 409 y no borra; sin pedidos sí borra
- Frontend, test/utilidades.test.js: esStockBajo(4) es true y esStockBajo(5) es false.
