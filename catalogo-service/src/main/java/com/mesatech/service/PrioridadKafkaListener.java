package com.mesatech.catalogo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.catalogo.config.OperacionLogger;
import com.mesatech.catalogo.dto.PrioridadNombreEventDTO;
import com.mesatech.catalogo.model.AuditoriaPrioridad;
import com.mesatech.catalogo.repository.AuditoriaPrioridadRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrioridadKafkaListener {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final AuditoriaPrioridadRepository auditoriaRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OperacionLogger operacionLogger;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Value("${app.kafka.topics.prioridades-nombre-dlt}")
    private String topicoDlt;

    @KafkaListener(
            topics = "${app.kafka.topics.prioridades-nombre}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.consumer.concurrency:3}"
    )
    public void consumirCambioNombrePrioridad(ConsumerRecord<String, String> record) {
        String key = record.key();
        String payload = record.value();
        PrioridadNombreEventDTO dto;

        try {
            dto = objectMapper.readValue(payload, PrioridadNombreEventDTO.class);
        } catch (Exception e) {
            operacionLogger.registrar(
                    "ERROR", groupId, record.topic(), record.partition(), record.offset(),
                    key, "MALFORMED_JSON", "RECHAZO_PARSE_JSON: " + e.getMessage()
            );
            kafkaTemplate.send(topicoDlt, key, payload);
            return;
        }

        // Validacion explicita del DTO antes de ejecutar la regla de negocio
        Set<ConstraintViolation<PrioridadNombreEventDTO>> violaciones = validator.validate(dto);
        if (!violaciones.isEmpty()) {
            String detalleRechazo = violaciones.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));

            operacionLogger.registrar(
                    "WARN", groupId, record.topic(), record.partition(), record.offset(),
                    key, dto.getEventId(), "RECHAZADO_VALIDACION -> " + detalleRechazo
            );
            // Enviar a DLT y NO guardar en RDS
            kafkaTemplate.send(topicoDlt, key, payload);
            return;
        }

        // Regla de negocio: diferencia solo de mayusculas/espacios vs cambio real de nombre
        String anteriorNormalizado = dto.getNombreAnterior().trim().toLowerCase();
        String nuevoNormalizado = dto.getNombreNuevo().trim().toLowerCase();

        String decision = anteriorNormalizado.equals(nuevoNormalizado)
                ? "CORRECCION_FORMATO"
                : "REQUIERE_REVISION_CATALOGO";

        AuditoriaPrioridad auditoria = AuditoriaPrioridad.builder()
                .eventId(dto.getEventId())
                .prioridadId(dto.getPrioridadId())
                .nombreAnterior(dto.getNombreAnterior())
                .nombreNuevo(dto.getNombreNuevo())
                .resultadoDecision(decision)
                .particion(record.partition())
                .offsetKafka(record.offset())
                .fechaProcesamiento(Instant.now())
                .build();

        auditoriaRepository.save(auditoria);

        operacionLogger.registrar(
                "INFO", groupId, record.topic(), record.partition(), record.offset(),
                key, dto.getEventId(), "GUARDADO_RDS -> " + decision
        );
    }
}