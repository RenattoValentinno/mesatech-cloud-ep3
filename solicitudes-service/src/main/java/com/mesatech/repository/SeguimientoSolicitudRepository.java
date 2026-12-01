package com.mesatech.solicitudes.repository;

import com.mesatech.solicitudes.model.SeguimientoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SeguimientoSolicitudRepository extends JpaRepository<SeguimientoSolicitud, Long> {
    Optional<SeguimientoSolicitud> findByEventId(String eventId);
}