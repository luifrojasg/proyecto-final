package com.tienda.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** Spec 002: validaciones del pedido. */
class PedidoRequestValidacionTest {

    private static Validator validador;

    @BeforeAll
    static void crearValidador() {
        validador = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Set<String> errores(PedidoRequest pedido) {
        return validador.validate(pedido).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    @Test
    void pedidoCorrectoNoTieneErrores() {
        assertThat(errores(new PedidoRequest(1L, 2, "Ana", "ana@correo.com"))).isEmpty();
    }

    @Test
    void correoInvalidoEsRechazado() {
        assertThat(errores(new PedidoRequest(1L, 2, "Ana", "malo"))).contains("El correo no es válido");
    }

    @Test
    void cantidadCeroEsRechazada() {
        assertThat(errores(new PedidoRequest(1L, 0, "Ana", "ana@correo.com")))
                .contains("La cantidad debe ser al menos 1");
    }

    @Test
    void nombreVacioEsRechazado() {
        assertThat(errores(new PedidoRequest(1L, 1, "", "ana@correo.com")))
                .contains("El nombre del cliente es obligatorio");
    }
}
