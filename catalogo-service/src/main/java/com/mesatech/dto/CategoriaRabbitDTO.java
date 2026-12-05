package com.mesatech.catalogo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaRabbitDTO {
    private Long categoriaId;
    private String nombre;
    private String descripcion;
    private Boolean activa;
    private String timestamp;
}