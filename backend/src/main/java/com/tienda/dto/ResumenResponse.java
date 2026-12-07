package com.tienda.dto;

import java.math.BigDecimal;
import java.util.List;

/** Resumen de la tienda (CA-05.2). */
public record ResumenResponse(
        long totalProductos,
        long unidadesEnStock,
        List<ProductoBajoStock> productosBajoStock,
        long totalPedidos,
        BigDecimal ventasTotales
) {
    public record ProductoBajoStock(Long id, String nombre, Integer stock) {
    }
}
