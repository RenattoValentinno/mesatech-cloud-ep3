package com.mesatech.catalogo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "auditoria_prioridades")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaPrioridad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String eventId;

    @Column(nullable = false)
    private Long prioridadId;

    @Column(nullable = false, length = 60)
    private String nombreAnterior;

    @Column(nullable = false, length = 60)
    private String nombreNuevo;

    // REQUIERE_REVISION_CATALOGO o CORRECCION_FORMATO
    @Column(nullable = false, length = 40)
    private String resultadoDecision;

    @Column(nullable = false)
    private Integer particion;

    @Column(nullable = false)
    private Long offsetKafka;

    @Column(nullable = false)
    private Instant fechaProcesamiento;
}