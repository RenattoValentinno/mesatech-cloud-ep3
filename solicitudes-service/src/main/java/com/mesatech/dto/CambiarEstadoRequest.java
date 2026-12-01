package com.mesatech.solicitudes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CambiarEstadoRequest {
    @NotBlank(message = "El nuevo estado es obligatorio")
    @Pattern(regexp = "^(ABIERTA|EN_PROCESO|RESUELTA|CERRADA)$",
            message = "Estado permitido: ABIERTA, EN_PROCESO, RESUELTA, CERRADA")
    private String estadoNuevo;
}