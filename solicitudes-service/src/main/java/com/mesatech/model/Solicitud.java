package com.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "solicitudes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private Long categoriaId;

    // BAJA, MEDIA, ALTA
    @Column(nullable = false, length = 20)
    private String prioridad;

    // ABIERTA, EN_PROCESO, RESUELTA, CERRADA
    @Column(nullable = false, length = 25)
    private String estado;

    @Column(nullable = false)
    private Instant fechaCreacion;
}