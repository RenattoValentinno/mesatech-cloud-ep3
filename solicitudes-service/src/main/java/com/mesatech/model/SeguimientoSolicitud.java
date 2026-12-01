package com.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "seguimiento_solicitudes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeguimientoSolicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String eventId;

    @Column(nullable = false)
    private Long solicitudId;

    @Column(nullable = false, length = 20)
    private String prioridad;

    // ATENCION_PREFERENTE o ATENCION_NORMAL
    @Column(nullable = false, length = 35)
    private String tipoAtencion;

    @Column(nullable = false)
    private Integer particion;

    @Column(nullable = false)
    private Long offsetKafka;

    @Column(nullable = false)
    private Instant fechaProcesamiento;
}