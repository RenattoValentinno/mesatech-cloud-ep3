package com.mesatech.solicitudes.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudEstadoEventDTO {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 80)
    private String eventId;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser positivo")
    private Long solicitudId;

    @NotBlank(message = "estadoAnterior es obligatorio")
    @Pattern(regexp = "^(ABIERTA|EN_PROCESO|RESUELTA|CERRADA)$",
            message = "estadoAnterior debe ser ABIERTA, EN_PROCESO, RESUELTA o CERRADA")
    private String estadoAnterior;

    @NotBlank(message = "estadoNuevo es obligatorio")
    @Pattern(regexp = "^(ABIERTA|EN_PROCESO|RESUELTA|CERRADA)$",
            message = "estadoNuevo debe ser ABIERTA, EN_PROCESO, RESUELTA o CERRADA")
    private String estadoNuevo;

    @NotBlank(message = "occurredAt es obligatorio en formato ISO-8601 UTC")
    private String occurredAt;
}