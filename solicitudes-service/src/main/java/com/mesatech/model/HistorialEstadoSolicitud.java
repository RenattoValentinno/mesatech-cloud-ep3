package com.mesatech.solicitudes.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "historial_estado_solicitud")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialEstadoSolicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String eventId;

    @Column(nullable = false)
    private Long solicitudId;

    @Column(nullable = false, length = 25)
    private String estadoAnterior;

    @Column(nullable = false, length = 25)
    private String estadoNuevo;

    // SALIO_DE_ATENCION o EN_SEGUIMIENTO
    @Column(nullable = false, length = 35)
    private String decisionSeguimiento;

    @Column(nullable = false)
    private Integer particion;

    @Column(nullable = false)
    private Long offsetKafka;

    @Column(nullable = false)
    private Instant fechaProcesamiento;
}