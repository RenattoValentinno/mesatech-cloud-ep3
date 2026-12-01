package com.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "categorias_replica")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaReplica {
    @Id
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private Boolean activa;

    @Column(nullable = false)
    private Instant fechaSincronizacion;
}