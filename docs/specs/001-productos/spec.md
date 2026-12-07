# 001 - Gestión de productos

## Objetivo
Que la dueña de la tienda pueda mantener el inventario al día y encontrar productos rápido.

## Historias
- Como administradora, quiero ver la lista de productos con nombre, precio y stock.
- Como administradora, quiero crear un producto con nombre, descripción, precio y stock.
- Como administradora, quiero editar un producto.
- Como administradora, quiero eliminar un producto que ya no vendo.
- Como administradora, quiero buscar productos por nombre.

## Criterios de aceptación
- [x] Al abrir la página, se ve la lista de productos ordenada por nombre con nombre, precio y stock.
- [x] Al guardar un producto con nombre, precio ≥ 0 y stock ≥ 0, aparece en la lista.
- [x] Si el nombre está vacío o el precio o el stock son negativos, no se guarda y se muestra el motivo.
- [x] Al editar un producto, se guardan los nuevos valores.
- [x] Al eliminar un producto sin pedidos, desaparece de la lista.
- [x] Al intentar eliminar un producto con pedidos, no se borra y se explica el motivo.
- [x] Al escribir parte del nombre en el buscador (sin importar mayúsculas), solo se ven los productos que coinciden.
- [x] Los productos con menos de 5 unidades se marcan como "bajo".
- [ ] Hay pruebas unitarias para validar, listar, buscar, crear, eliminar y el caso de producto con pedidos, y todas pasan.

## Fuera de alcance
- Categorías, fotos de productos, importar productos desde Excel.
