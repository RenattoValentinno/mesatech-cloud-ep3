package com.mesatech.catalogo.dto;

import lombok.*;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaRabbitDTO {
    private Long categoriaId;
    private String nombre;
    private String descripcion;
    private Boolean activa;
    private Instant timestamp;
}