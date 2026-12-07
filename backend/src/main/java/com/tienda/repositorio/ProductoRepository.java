package com.tienda.repositorio;

import com.tienda.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Búsqueda por parte del nombre, sin importar mayúsculas (HU-02). */
    List<Producto> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Producto> findAllByOrderByNombreAsc();

    /** Productos con stock por debajo del límite (CA-05.2). */
    List<Producto> findByStockLessThanOrderByStockAsc(Integer limite);

    /** Suma de todas las unidades; devuelve null si no hay productos. */
    @Query("select sum(p.stock) from Producto p")
    Long sumarStock();
}
