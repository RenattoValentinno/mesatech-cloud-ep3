package com.mesatech.solicitudes.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudCreadaEventDTO {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 80)
    private String eventId;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser positivo")
    private Long solicitudId;

    @NotBlank(message = "titulo no puede estar vacio")
    @Size(min = 3, max = 150, message = "titulo debe tener entre 3 y 150 caracteres")
    private String titulo;

    @NotNull(message = "categoriaId es obligatorio")
    @Positive(message = "categoriaId debe ser positivo")
    private Long categoriaId;

    @NotBlank(message = "prioridad es obligatoria")
    @Pattern(regexp = "^(BAJA|MEDIA|ALTA)$", message = "prioridad debe ser BAJA, MEDIA o ALTA")
    private String prioridad;

    @NotBlank(message = "occurredAt es obligatorio en formato ISO-8601 UTC")
    private String occurredAt;
}