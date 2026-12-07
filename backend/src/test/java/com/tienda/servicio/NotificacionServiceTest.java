package com.tienda.servicio;

import com.tienda.modelo.Pedido;
import com.tienda.modelo.Producto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/** Spec 003: contenido del correo de notificación. */
class NotificacionServiceTest {

    private final NotificacionService servicio = new NotificacionService("", "", "");

    private Pedido pedido(String cliente, int stockRestante) {
        Producto silla = new Producto("Silla ergonómica", "", new BigDecimal("550000"), stockRestante);
        silla.setId(6L);
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setProducto(silla);
        pedido.setCantidad(1);
        pedido.setClienteNombre(cliente);
        pedido.setClienteCorreo("ana@correo.com");
        pedido.setTotal(new BigDecimal("550000"));
        return pedido;
    }

    @Test
    void incluyeLosDatosDelPedido() {
        String html = servicio.construirHtml(pedido("Ana", 10));

        assertThat(html).contains("Nuevo pedido #1", "Silla ergonómica", "550.000", "Ana", "ana@correo.com");
    }

    @Test
    void incluyeAlertaCuandoQuedaPocoStock() {
        assertThat(servicio.construirHtml(pedido("Ana", 2))).contains("Stock bajo", "quedan 2 unidades");
    }

    @Test
    void noIncluyeAlertaConStockSuficiente() {
        assertThat(servicio.construirHtml(pedido("Ana", 10))).doesNotContain("Stock bajo");
    }

    @Test
    void escapaElHtmlQueEscribeElCliente() {
        String html = servicio.construirHtml(pedido("<script>alert(1)</script>", 10));

        assertThat(html).contains("&lt;script&gt;").doesNotContain("<script>");
    }

    @Test
    void sinUrlConfiguradaNoLanzaExcepcion() {
        assertThatCode(() -> servicio.notificarPedido(pedido("Ana", 3))).doesNotThrowAnyException();
    }
}
