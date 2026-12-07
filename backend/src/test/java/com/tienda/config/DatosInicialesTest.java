package com.tienda.config;

import com.tienda.modelo.Producto;
import com.tienda.repositorio.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Spec 000: datos de ejemplo solo cuando la tabla está vacía. */
@ExtendWith(MockitoExtension.class)
class DatosInicialesTest {

    @Mock
    private ProductoRepository productoRepository;

    @Captor
    private ArgumentCaptor<List<Producto>> captor;

    @Test
    void cargaSeisProductosSiLaTablaEstaVacia() {
        when(productoRepository.count()).thenReturn(0L);

        new DatosIniciales(productoRepository).run();

        verify(productoRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(6);
    }

    @Test
    void noCargaNadaSiYaHayProductos() {
        when(productoRepository.count()).thenReturn(3L);

        new DatosIniciales(productoRepository).run();

        verify(productoRepository, never()).saveAll(any());
    }
}
