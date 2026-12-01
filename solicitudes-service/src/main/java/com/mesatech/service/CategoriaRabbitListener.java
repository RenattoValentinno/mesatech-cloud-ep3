package com.mesatech.solicitudes.service;

import com.mesatech.solicitudes.config.RabbitMQConsumerConfig;
import com.mesatech.solicitudes.dto.CategoriaRabbitDTO;
import com.mesatech.solicitudes.model.CategoriaReplica;
import com.mesatech.solicitudes.repository.CategoriaReplicaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaRabbitListener {

    private final CategoriaReplicaRepository categoriaReplicaRepository;

    @RabbitListener(queues = RabbitMQConsumerConfig.QUEUE_CATEGORIAS)
    public void recibirCategoriaCreada(CategoriaRabbitDTO mensaje) {
        log.info("[RabbitMQ] Categoria recibida: id={}, nombre={}", mensaje.getCategoriaId(), mensaje.getNombre());

        CategoriaReplica replica = CategoriaReplica.builder()
                .id(mensaje.getCategoriaId())
                .nombre(mensaje.getNombre())
                .descripcion(mensaje.getDescripcion())
                .activa(mensaje.getActiva() != null ? mensaje.getActiva() : true)
                .fechaSincronizacion(Instant.now())
                .build();

        categoriaReplicaRepository.save(replica);
    }
}