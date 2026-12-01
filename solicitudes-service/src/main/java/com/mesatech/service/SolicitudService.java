package com.mesatech.solicitudes.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.solicitudes.config.OperacionLogger;
import com.mesatech.solicitudes.dto.*;
import com.mesatech.solicitudes.model.CategoriaReplica;
import com.mesatech.solicitudes.model.Solicitud;
import com.mesatech.solicitudes.repository.CategoriaReplicaRepository;
import com.mesatech.solicitudes.repository.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final CategoriaReplicaRepository categoriaReplicaRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final OperacionLogger operacionLogger;

    @Value("${app.kafka.topics.solicitudes-creadas}")
    private String topicoCreadas;

    @Value("${app.kafka.topics.solicitudes-estado}")
    private String topicoEstado;

    @Transactional
    public Solicitud crearSolicitud(CrearSolicitudRequest req) {
        if (!categoriaReplicaRepository.existsById(req.getCategoriaId())) {
            throw new IllegalArgumentException(
                    "La categoriaId=" + req.getCategoriaId() + " no existe en solicitudes-service (verifica sincronizacion RabbitMQ)");
        }

        Solicitud solicitud = Solicitud.builder()
                .titulo(req.getTitulo().trim())
                .descripcion(req.getDescripcion())
                .categoriaId(req.getCategoriaId())
                .prioridad(req.getPrioridad().toUpperCase())
                .estado("ABIERTA")
                .fechaCreacion(Instant.now())
                .build();

        Solicitud guardada = solicitudRepository.save(solicitud);

        String eventId = "evt-crea-" + UUID.randomUUID().toString().substring(0, 8);
        SolicitudCreadaEventDTO evento = SolicitudCreadaEventDTO.builder()
                .eventId(eventId)
                .solicitudId(guardada.getId())
                .titulo(guardada.getTitulo())
                .categoriaId(guardada.getCategoriaId())
                .prioridad(guardada.getPrioridad())
                .occurredAt(Instant.now().toString())
                .build();

        publicarEvento(topicoCreadas, String.valueOf(guardada.getId()), eventId, evento);
        return guardada;
    }

    @Transactional
    public Solicitud cambiarEstado(Long solicitudId, String estadoNuevo) {
        Solicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada: " + solicitudId));

        String estadoAnterior = solicitud.getEstado();
        String nuevoNormalizado = estadoNuevo.toUpperCase();
        solicitud.setEstado(nuevoNormalizado);
        Solicitud actualizada = solicitudRepository.save(solicitud);

        String eventId = "evt-est-" + UUID.randomUUID().toString().substring(0, 8);
        SolicitudEstadoEventDTO evento = SolicitudEstadoEventDTO.builder()
                .eventId(eventId)
                .solicitudId(actualizada.getId())
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(nuevoNormalizado)
                .occurredAt(Instant.now().toString())
                .build();

        // La key es solicitudId: dos cambios sucesivos van a la misma particion en orden
        publicarEvento(topicoEstado, String.valueOf(actualizada.getId()), eventId, evento);
        return actualizada;
    }

    public List<Solicitud> listarSolicitudesV1() {
        return solicitudRepository.findAll();
    }

    public List<SolicitudV2Response> listarSolicitudesV2() {
        return solicitudRepository.findAll().stream().map(s -> {
            String catNombre = categoriaReplicaRepository.findById(s.getCategoriaId())
                    .map(CategoriaReplica::getNombre)
                    .orElse("Sin categoria");
            int sla = switch (s.getPrioridad()) {
                case "ALTA" -> 4;
                case "MEDIA" -> 24;
                default -> 72;
            };
            return SolicitudV2Response.builder()
                    .apiVersion("v2")
                    .id(s.getId())
                    .titulo(s.getTitulo())
                    .descripcion(s.getDescripcion())
                    .categoriaId(s.getCategoriaId())
                    .categoriaNombre(catNombre)
                    .prioridad(s.getPrioridad())
                    .estado(s.getEstado())
                    .slaHorasEstimado(sla)
                    .fechaCreacion(s.getFechaCreacion())
                    .build();
        }).toList();
    }

    public void publicarLoteLag(int cantidad) {
        // Usa 12 keys distintas para garantizar distribucion uniforme en las 3 particiones
        for (int i = 1; i <= cantidad; i++) {
            long fakeSolicitudId = 1000L + (i % 12);
            String eventId = String.format("evt-lote-%03d-%s", i, UUID.randomUUID().toString().substring(0, 5));
            SolicitudCreadaEventDTO evento = SolicitudCreadaEventDTO.builder()
                    .eventId(eventId)
                    .solicitudId(fakeSolicitudId)
                    .titulo("Incidencia masiva #" + i)
                    .categoriaId(1L)
                    .prioridad(i % 2 == 0 ? "ALTA" : "MEDIA")
                    .occurredAt(Instant.now().toString())
                    .build();
            publicarEvento(topicoCreadas, String.valueOf(fakeSolicitudId), eventId, evento);
        }
    }

    public void publicarRawJson(String topico, String key, String rawJson) {
        kafkaTemplate.send(topico, key, rawJson);
    }

    private void publicarEvento(String topico, String key, String eventId, Object dto) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            kafkaTemplate.send(topico, key, payload).whenComplete((result, ex) -> {
                if (ex == null && result != null) {
                    operacionLogger.registrar(
                            "INFO", "PRODUCER", topico,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            key, eventId, "ENVIO_CONFIRMADO"
                    );
                } else {
                    operacionLogger.registrar(
                            "ERROR", "PRODUCER", topico,
                            -1, -1L, key, eventId,
                            "FALLO_ENVIO: " + (ex != null ? ex.getMessage() : "desconocido")
                    );
                }
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializando evento Kafka", e);
        }
    }
}