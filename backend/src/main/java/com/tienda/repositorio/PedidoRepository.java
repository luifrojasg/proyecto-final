package com.tienda.repositorio;

import com.tienda.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Últimos 20 pedidos, los más recientes primero (CA-05.1). */
    List<Pedido> findTop20ByOrderByFechaDesc();

    /** ¿El producto tiene pedidos? (CA-01.6). */
    boolean existsByProductoId(Long productoId);

    /** Total vendido; devuelve null si no hay pedidos. */
    @Query("select sum(p.total) from Pedido p")
    BigDecimal sumarVentas();
}
