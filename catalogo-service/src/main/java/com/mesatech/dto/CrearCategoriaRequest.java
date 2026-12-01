package com.mesatech.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CrearCategoriaRequest {
    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Size(min = 3, max = 80)
    private String nombre;

    @Size(max = 255)
    private String descripcion;
}