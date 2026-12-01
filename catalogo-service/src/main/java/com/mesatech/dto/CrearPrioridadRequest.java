package com.mesatech.catalogo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CrearPrioridadRequest {
    @NotBlank(message = "El nombre de la prioridad es obligatorio")
    @Size(min = 2, max = 60)
    private String nombre;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer nivel;
}