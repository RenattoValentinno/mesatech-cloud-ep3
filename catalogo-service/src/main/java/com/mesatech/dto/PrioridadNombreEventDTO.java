package com.mesatech.catalogo.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrioridadNombreEventDTO {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 80, message = "eventId no puede superar 80 caracteres")
    private String eventId;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser un entero positivo")
    private Long prioridadId;

    @NotBlank(message = "nombreAnterior es obligatorio")
    @Size(min = 2, max = 60, message = "nombreAnterior debe tener entre 2 y 60 caracteres")
    private String nombreAnterior;

    @NotBlank(message = "nombreNuevo no puede estar vacio ni contener solo espacios")
    @Size(min = 2, max = 60, message = "nombreNuevo debe tener entre 2 y 60 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9 _-]+$", message = "nombreNuevo contiene caracteres no permitidos")
    private String nombreNuevo;

    @NotBlank(message = "occurredAt es obligatorio en formato ISO-8601 UTC")
    private String occurredAt;
}