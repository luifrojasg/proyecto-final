package com.tienda.controlador;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Spec 000: los errores llegan como JSON con status y message. */
class ManejadorErroresTest {

    @Test
    void devuelveElCodigoYElMensajeDeLaExcepcion() {
        ResponseEntity<Map<String, Object>> respuesta = new ManejadorErrores()
                .errorConEstado(new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar"));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(409);
        assertThat(respuesta.getBody())
                .containsEntry("status", 409)
                .containsEntry("message", "No se puede eliminar");
    }
}
