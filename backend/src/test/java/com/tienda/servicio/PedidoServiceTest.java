package com.tienda.servicio;

import com.tienda.dto.PedidoRequest;
import com.tienda.modelo.Pedido;
import com.tienda.modelo.Producto;
import com.tienda.repositorio.PedidoRepository;
import com.tienda.repositorio.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Spec 002: reglas de negocio al crear un pedido. */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private NotificacionService notificacionService;

    @InjectMocks
    private PedidoService pedidoService;

    private Producto silla(int stock) {
        Producto silla = new Producto("Silla ergonómica", "Soporte lumbar", new BigDecimal("550000"), stock);
        silla.setId(6L);
        return silla;
    }

    @Test
    void pedidoValidoCalculaElTotalDescuentaStockYNotifica() {
        Producto silla = silla(3);
        when(productoRepository.findById(6L)).thenReturn(Optional.of(silla));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacion -> {
            Pedido pedido = invocacion.getArgument(0);
            pedido.setId(1L);
            return pedido;
        });

        Pedido pedido = pedidoService.crear(new PedidoRequest(6L, 2, " Ana ", "ana@correo.com"));

        assertThat(pedido.getTotal()).isEqualByComparingTo(new BigDecimal("1100000"));
        assertThat(pedido.getClienteNombre()).isEqualTo("Ana");
        assertThat(silla.getStock()).isEqualTo(1);
        verify(productoRepository).save(silla);
        verify(notificacionService).notificarPedido(pedido);
    }

    @Test
    void stockInsuficienteResponde400YNoGuardaNiNotifica() {
        when(productoRepository.findById(6L)).thenReturn(Optional.of(silla(2)));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pedidoService.crear(new PedidoRequest(6L, 5, "Ana", "ana@correo.com")));

        assertThat(error.getStatusCode().value()).isEqualTo(400);
        assertThat(error.getReason()).isEqualTo("Stock insuficiente. Disponibles: 2");
        verify(pedidoRepository, never()).save(any());
        verify(notificacionService, never()).notificarPedido(any());
    }

    @Test
    void productoInexistenteResponde404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pedidoService.crear(new PedidoRequest(99L, 1, "Ana", "ana@correo.com")));

        assertThat(error.getStatusCode().value()).isEqualTo(404);
    }
}
