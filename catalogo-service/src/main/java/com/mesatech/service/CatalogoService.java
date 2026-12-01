package com.mesatech.catalogo.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.catalogo.config.OperacionLogger;
import com.mesatech.catalogo.config.RabbitMQConfig;
import com.mesatech.catalogo.dto.*;
import com.mesatech.catalogo.model.Categoria;
import com.mesatech.catalogo.model.Prioridad;
import com.mesatech.catalogo.repository.CategoriaRepository;
import com.mesatech.catalogo.repository.PrioridadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final PrioridadRepository prioridadRepository;
    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final OperacionLogger operacionLogger;

    @Value("${app.kafka.topics.prioridades-nombre}")
    private String topicoPrioridades;

    @Transactional
    public Categoria crearCategoria(CrearCategoriaRequest req) {
        Categoria cat = Categoria.builder()
                .nombre(req.getNombre().trim())
                .descripcion(req.getDescripcion())
                .activa(true)
                .fechaCreacion(Instant.now())
                .build();
        Categoria guardada = categoriaRepository.save(cat);

        // Publicar evento de 5 campos en RabbitMQ (Continuidad EP2)
        CategoriaRabbitDTO eventoRabbit = CategoriaRabbitDTO.builder()
                .categoriaId(guardada.getId())
                .nombre(guardada.getNombre())
                .descripcion(guardada.getDescripcion())
                .activa(guardada.getActiva())
                .timestamp(guardada.getFechaCreacion())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_CATALOGO,
                RabbitMQConfig.ROUTING_KEY_CATEGORIA_CREADA,
                eventoRabbit
        );

        return guardada;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public Prioridad crearPrioridad(CrearPrioridadRequest req) {
        Prioridad p = Prioridad.builder()
                .nombre(req.getNombre().trim())
                .nivel(req.getNivel())
                .build();
        return prioridadRepository.save(p);
    }

    public List<Prioridad> listarPrioridades() {
        return prioridadRepository.findAll();
    }

    @Transactional
    public Prioridad cambiarNombrePrioridad(Long prioridadId, String nombreNuevo) {
        Prioridad prioridad = prioridadRepository.findById(prioridadId)
                .orElseThrow(() -> new IllegalArgumentException("Prioridad no encontrada: " + prioridadId));

        String nombreAnterior = prioridad.getNombre();
        prioridad.setNombre(nombreNuevo);
        Prioridad actualizada = prioridadRepository.save(prioridad);

        String eventId = "evt-prio-" + UUID.randomUUID().toString().substring(0, 8);
        PrioridadNombreEventDTO evento = PrioridadNombreEventDTO.builder()
                .eventId(eventId)
                .prioridadId(actualizada.getId())
                .nombreAnterior(nombreAnterior)
                .nombreNuevo(nombreNuevo)
                .occurredAt(Instant.now().toString())
                .build();

        publicarEventoPrioridad(String.valueOf(actualizada.getId()), evento);
        return actualizada;
    }

    public void publicarEventoPrioridad(String key, PrioridadNombreEventDTO evento) {
        try {
            String payload = objectMapper.writeValueAsString(evento);
            kafkaTemplate.send(topicoPrioridades, key, payload).whenComplete((result, ex) -> {
                if (ex == null && result != null) {
                    operacionLogger.registrar(
                            "INFO", "PRODUCER", topicoPrioridades,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset(),
                            key, evento.getEventId(), "ENVIO_CONFIRMADO"
                    );
                } else {
                    operacionLogger.registrar(
                            "ERROR", "PRODUCER", topicoPrioridades,
                            -1, -1L, key, evento.getEventId(),
                            "FALLO_ENVIO: " + (ex != null ? ex.getMessage() : "desconocido")
                    );
                }
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializando evento de prioridad", e);
        }
    }

    public void publicarRawJson(String key, String rawJson) {
        kafkaTemplate.send(topicoPrioridades, key, rawJson);
    }
}