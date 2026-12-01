package com.mesatech.solicitudes.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CrearSolicitudRequest {
    @NotBlank(message = "El titulo es obligatorio")
    @Size(min = 3, max = 150)
    private String titulo;

    @Size(max = 500)
    private String descripcion;

    @NotNull(message = "La categoriaId es obligatoria")
    @Positive
    private Long categoriaId;

    @NotBlank(message = "La prioridad es obligatoria")
    @Pattern(regexp = "^(BAJA|MEDIA|ALTA)$", message = "Prioridad permitida: BAJA, MEDIA, ALTA")
    private String prioridad;
}