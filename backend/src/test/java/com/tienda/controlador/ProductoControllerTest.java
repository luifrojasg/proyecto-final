package com.tienda.controlador;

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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Spec 001: listar, buscar, crear y eliminar productos. */
@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ProductoController controller;

    private Producto producto(long id, String nombre) {
        Producto producto = new Producto(nombre, "", new BigDecimal("1000"), 10);
        producto.setId(id);
        return producto;
    }

    @Test
    void listarSinTextoDevuelveTodosOrdenados() {
        when(productoRepository.findAllByOrderByNombreAsc()).thenReturn(List.of(producto(1L, "Mouse")));

        assertThat(controller.listar(null)).hasSize(1);
        verify(productoRepository, never()).findByNombreContainingIgnoreCaseOrderByNombreAsc(any());
    }

    @Test
    void listarConTextoUsaLaBusqueda() {
        when(productoRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc("tecl"))
                .thenReturn(List.of(producto(2L, "Teclado mecánico")));

        assertThat(controller.listar("  tecl ")).extracting(Producto::getNombre).containsExactly("Teclado mecánico");
    }

    @Test
    void obtenerUnProductoInexistenteResponde404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> controller.obtener(99L));
        assertThat(error.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void crearIgnoraElIdQueVieneEnElCuerpoYLimpiaElNombre() {
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Producto guardado = controller.crear(producto(50L, "  Cámara web  "));

        assertThat(guardado.getId()).isNull();
        assertThat(guardado.getNombre()).isEqualTo("Cámara web");
    }

    @Test
    void eliminarUnProductoConPedidosResponde409YNoLoBorra() {
        when(productoRepository.findById(6L)).thenReturn(Optional.of(producto(6L, "Silla ergonómica")));
        when(pedidoRepository.existsByProductoId(6L)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> controller.eliminar(6L));
        assertThat(error.getStatusCode().value()).isEqualTo(409);
        assertThat(error.getReason()).contains("tiene pedidos");
        verify(productoRepository, never()).delete(any());
    }

    @Test
    void eliminarUnProductoSinPedidosLoBorra() {
        Producto mouse = producto(2L, "Mouse");
        when(productoRepository.findById(2L)).thenReturn(Optional.of(mouse));
        when(pedidoRepository.existsByProductoId(2L)).thenReturn(false);

        controller.eliminar(2L);

        verify(productoRepository).delete(mouse);
    }
}
