package com.mesatech.solicitudes.repository;

import com.mesatech.solicitudes.model.HistorialEstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstadoSolicitud, Long> {
    Optional<HistorialEstadoSolicitud> findByEventId(String eventId);
    List<HistorialEstadoSolicitud> findBySolicitudIdOrderByOffsetKafkaAsc(Long solicitudId);
}