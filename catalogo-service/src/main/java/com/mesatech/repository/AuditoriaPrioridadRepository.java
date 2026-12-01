package com.mesatech.catalogo.repository;

import com.mesatech.catalogo.model.AuditoriaPrioridad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuditoriaPrioridadRepository extends JpaRepository<AuditoriaPrioridad, Long> {
    Optional<AuditoriaPrioridad> findByEventId(String eventId);
}