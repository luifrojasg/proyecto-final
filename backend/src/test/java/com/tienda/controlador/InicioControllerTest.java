package com.tienda.controlador;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Spec 000: el backend responde que está funcionando. */
class InicioControllerTest {

    @Test
    void respondeQueEstaFuncionando() {
        Map<String, String> respuesta = new InicioController().inicio();

        assertThat(respuesta).containsEntry("estado", "funcionando");
    }
}
