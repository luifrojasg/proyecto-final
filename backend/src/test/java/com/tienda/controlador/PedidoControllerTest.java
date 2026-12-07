package com.tienda.controlador;

import com.tienda.dto.ResumenResponse;
import com.tienda.modelo.Producto;
import com.tienda.repositorio.PedidoRepository;
import com.tienda.repositorio.ProductoRepository;
import com.tienda.servicio.PedidoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/** Spec 002: resumen de la tienda. */
@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoController controller;

    @Test
    void resumenSinDatosDevuelveCerosEnVezDeNull() {
        when(productoRepository.findByStockLessThanOrderByStockAsc(5)).thenReturn(List.of());
        when(productoRepository.sumarStock()).thenReturn(null);
        when(pedidoRepository.sumarVentas()).thenReturn(null);

        ResumenResponse resumen = controller.resumen();

        assertThat(resumen.unidadesEnStock()).isZero();
        assertThat(resumen.ventasTotales()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resumen.productosBajoStock()).isEmpty();
    }

    @Test
    void resumenConDatosDevuelveLosTotalesYElStockBajo() {
        Producto silla = new Producto("Silla ergonómica", "", new BigDecimal("550000"), 2);
        silla.setId(6L);
        when(productoRepository.findByStockLessThanOrderByStockAsc(5)).thenReturn(List.of(silla));
        when(productoRepository.count()).thenReturn(6L);
        when(productoRepository.sumarStock()).thenReturn(89L);
        when(pedidoRepository.count()).thenReturn(1L);
        when(pedidoRepository.sumarVentas()).thenReturn(new BigDecimal("550000"));

        ResumenResponse resumen = controller.resumen();

        assertThat(resumen.totalProductos()).isEqualTo(6L);
        assertThat(resumen.unidadesEnStock()).isEqualTo(89L);
        assertThat(resumen.totalPedidos()).isEqualTo(1L);
        assertThat(resumen.ventasTotales()).isEqualByComparingTo(new BigDecimal("550000"));
        assertThat(resumen.productosBajoStock())
                .extracting(ResumenResponse.ProductoBajoStock::nombre)
                .containsExactly("Silla ergonómica");
    }
}
