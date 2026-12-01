package com.mesatech.solicitudes.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.solicitudes.config.OperacionLogger;
import com.mesatech.solicitudes.dto.SolicitudCreadaEventDTO;
import com.mesatech.solicitudes.dto.SolicitudEstadoEventDTO;
import com.mesatech.solicitudes.model.HistorialEstadoSolicitud;
import com.mesatech.solicitudes.model.SeguimientoSolicitud;
import com.mesatech.solicitudes.repository.HistorialEstadoRepository;
import com.mesatech.solicitudes.repository.SeguimientoSolicitudRepository;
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
public class SolicitudesKafkaListener {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final SeguimientoSolicitudRepository seguimientoRepository;
    private final HistorialEstadoRepository historialEstadoRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OperacionLogger operacionLogger;

    @Value("${app.kafka.groups.creadas}")
    private String groupCreadas;

    @Value("${app.kafka.groups.estado}")
    private String groupEstado;

    @Value("${app.kafka.topics.solicitudes-creadas-dlt}")
    private String topicoCreadasDlt;

    @Value("${app.kafka.topics.solicitudes-estado-dlt}")
    private String topicoEstadoDlt;

    // Permite simular carga controlada (0 ms en operacion normal, ej. 150 ms en prueba de lag)
    @Value("${app.kafka.consumer.simulated-delay-ms:0}")
    private long simulatedDelayMs;

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-creadas}",
            groupId = "${app.kafka.groups.creadas}",
            concurrency = "${app.kafka.consumer.concurrency.creadas:3}"
    )
    public void consumirSolicitudCreada(ConsumerRecord<String, String> record) {
        aplicarDelaySimulado();
        String key = record.key();
        String payload = record.value();
        SolicitudCreadaEventDTO dto;

        try {
            dto = objectMapper.readValue(payload, SolicitudCreadaEventDTO.class);
        } catch (Exception e) {
            operacionLogger.registrar(
                    "ERROR", groupCreadas, record.topic(), record.partition(), record.offset(),
                    key, "MALFORMED_JSON", "RECHAZO_PARSE_JSON: " + e.getMessage()
            );
            kafkaTemplate.send(topicoCreadasDlt, key, payload);
            return;
        }

        Set<ConstraintViolation<SolicitudCreadaEventDTO>> violaciones = validator.validate(dto);
        if (!violaciones.isEmpty()) {
            String detalle = violaciones.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            operacionLogger.registrar(
                    "WARN", groupCreadas, record.topic(), record.partition(), record.offset(),
                    key, dto.getEventId(), "RECHAZADO_VALIDACION -> " + detalle
            );
            kafkaTemplate.send(topicoCreadasDlt, key, payload);
            return;
        }

        // Regla de negocio: ALTA -> ATENCION_PREFERENTE, demas validas -> ATENCION_NORMAL
        String tipoAtencion = "ALTA".equalsIgnoreCase(dto.getPrioridad())
                ? "ATENCION_PREFERENTE"
                : "ATENCION_NORMAL";

        SeguimientoSolicitud seguimiento = SeguimientoSolicitud.builder()
                .eventId(dto.getEventId())
                .solicitudId(dto.getSolicitudId())
                .prioridad(dto.getPrioridad().toUpperCase())
                .tipoAtencion(tipoAtencion)
                .particion(record.partition())
                .offsetKafka(record.offset())
                .fechaProcesamiento(Instant.now())
                .build();

        seguimientoRepository.save(seguimiento);

        operacionLogger.registrar(
                "INFO", groupCreadas, record.topic(), record.partition(), record.offset(),
                key, dto.getEventId(), "GUARDADO_RDS -> " + tipoAtencion
        );
    }

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-estado}",
            groupId = "${app.kafka.groups.estado}",
            concurrency = "${app.kafka.consumer.concurrency.estado:3}"
    )
    public void consumirCambioEstado(ConsumerRecord<String, String> record) {
        String key = record.key();
        String payload = record.value();
        SolicitudEstadoEventDTO dto;

        try {
            dto = objectMapper.readValue(payload, SolicitudEstadoEventDTO.class);
        } catch (Exception e) {
            operacionLogger.registrar(
                    "ERROR", groupEstado, record.topic(), record.partition(), record.offset(),
                    key, "MALFORMED_JSON", "RECHAZO_PARSE_JSON: " + e.getMessage()
            );
            kafkaTemplate.send(topicoEstadoDlt, key, payload);
            return;
        }

        Set<ConstraintViolation<SolicitudEstadoEventDTO>> violaciones = validator.validate(dto);
        if (!violaciones.isEmpty()) {
            String detalle = violaciones.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            operacionLogger.registrar(
                    "WARN", groupEstado, record.topic(), record.partition(), record.offset(),
                    key, dto.getEventId(), "RECHAZADO_VALIDACION -> " + detalle
            );
            kafkaTemplate.send(topicoEstadoDlt, key, payload);
            return;
        }

        // Regla de negocio: RESUELTA o CERRADA -> SALIO_DE_ATENCION, otros -> EN_SEGUIMIENTO
        String nuevo = dto.getEstadoNuevo().toUpperCase();
        String decision = ("RESUELTA".equals(nuevo) || "CERRADA".equals(nuevo))
                ? "SALIO_DE_ATENCION"
                : "EN_SEGUIMIENTO";

        HistorialEstadoSolicitud historial = HistorialEstadoSolicitud.builder()
                .eventId(dto.getEventId())
                .solicitudId(dto.getSolicitudId())
                .estadoAnterior(dto.getEstadoAnterior().toUpperCase())
                .estadoNuevo(nuevo)
                .decisionSeguimiento(decision)
                .particion(record.partition())
                .offsetKafka(record.offset())
                .fechaProcesamiento(Instant.now())
                .build();

        historialEstadoRepository.save(historial);

        operacionLogger.registrar(
                "INFO", groupEstado, record.topic(), record.partition(), record.offset(),
                key, dto.getEventId(),
                String.format("GUARDADO_RDS -> %s (%s -> %s)", decision, dto.getEstadoAnterior(), nuevo)
        );
    }

    private void aplicarDelaySimulado() {
        if (simulatedDelayMs > 0) {
            try {
                Thread.sleep(simulatedDelayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}