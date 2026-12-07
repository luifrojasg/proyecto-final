package com.tienda.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Ruta raíz para comprobar rápido que el backend está vivo. */
@RestController
public class InicioController {

    @GetMapping("/")
    public Map<String, String> inicio() {
        return Map.of(
                "servicio", "API de la Tienda",
                "estado", "funcionando",
                "productos", "/api/productos",
                "pedidos", "/api/pedidos",
                "resumen", "/api/resumen"
        );
    }
}
