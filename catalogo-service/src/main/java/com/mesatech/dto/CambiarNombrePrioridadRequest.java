package com.mesatech.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CambiarNombrePrioridadRequest {
    @NotBlank(message = "El nuevo nombre es obligatorio")
    @Size(min = 2, max = 60)
    private String nombreNuevo;
}