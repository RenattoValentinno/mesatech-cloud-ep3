package com.mesatech.solicitudes.dto;

import lombok.*;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SolicitudV2Response {
    private String apiVersion;
    private Long id;
    private String titulo;
    private String descripcion;
    private Long categoriaId;
    private String categoriaNombre;
    private String prioridad;
    private String estado;
    private Integer slaHorasEstimado;
    private Instant fechaCreacion;
}