package com.tienda.modelo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Spec 001: validaciones del producto. */
class ProductoValidacionTest {

    private static Validator validador;

    @BeforeAll
    static void crearValidador() {
        validador = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> errores(Producto producto) {
        return validador.validate(producto).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    @Test
    void productoCorrectoNoTieneErrores() {
        assertThat(errores(new Producto("Teclado", "RGB", new BigDecimal("180000"), 12))).isEmpty();
    }

    @Test
    void nombreVacioEsInvalido() {
        assertThat(errores(new Producto("  ", null, new BigDecimal("1000"), 1)))
                .contains("El nombre es obligatorio");
    }

    @Test
    void precioNegativoEsInvalido() {
        assertThat(errores(new Producto("Mouse", null, new BigDecimal("-5"), 1)))
                .contains("El precio no puede ser negativo");
    }

    @Test
    void stockNegativoEsInvalido() {
        assertThat(errores(new Producto("Mouse", null, new BigDecimal("1000"), -1)))
                .contains("El stock no puede ser negativo");
    }
}
