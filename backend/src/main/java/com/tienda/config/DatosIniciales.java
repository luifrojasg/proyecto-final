package com.tienda.config;

import com.tienda.modelo.Producto;
import com.tienda.repositorio.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Carga productos de ejemplo la primera vez que arranca (tabla vacía). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final ProductoRepository productoRepository;

    public DatosIniciales(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            return;
        }
        List<Producto> productos = List.of(
                new Producto("Teclado mecánico", "Teclado con switches rojos y luz RGB", new BigDecimal("180000"), 12),
                new Producto("Mouse inalámbrico", "Mouse óptico de 1600 DPI con receptor USB", new BigDecimal("45000"), 25),
                new Producto("Monitor 24 pulgadas", "Monitor Full HD IPS de 75 Hz", new BigDecimal("620000"), 6),
                new Producto("Audífonos con micrófono", "Audífonos de diadema para videollamadas", new BigDecimal("95000"), 4),
                new Producto("Memoria USB 64 GB", "Memoria USB 3.0", new BigDecimal("32000"), 40),
                new Producto("Silla ergonómica", "Silla de oficina con soporte lumbar", new BigDecimal("550000"), 3)
        );
        productoRepository.saveAll(productos);
        log.info("Se cargaron {} productos de ejemplo", productos.size());
    }
}
