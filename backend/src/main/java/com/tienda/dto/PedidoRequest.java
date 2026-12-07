package com.tienda.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que envía el frontend para crear un pedido (HU-03). */
public record PedidoRequest(
        @NotNull(message = "Debe elegir un producto")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer cantidad,

        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 120, message = "El nombre no puede pasar de 120 caracteres")
        String clienteNombre,

        @NotBlank(message = "El correo del cliente es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 160, message = "El correo no puede pasar de 160 caracteres")
        String clienteCorreo
) {
}
