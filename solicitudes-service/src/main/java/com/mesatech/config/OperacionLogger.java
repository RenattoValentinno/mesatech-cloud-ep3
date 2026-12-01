package com.mesatech.solicitudes.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;

@Component
@Slf4j
public class OperacionLogger {

    private static final Path LOG_FILE = Paths.get("operacion.log");

    public synchronized void registrar(String nivel, String grupo, String topico,
                                       Integer particion, Long offset, String key,
                                       String eventId, String resultado) {
        String linea = String.format(
                "{\"timestampUtc\":\"%s\",\"nivel\":\"%s\",\"servicio\":\"solicitudes-service\",\"grupo\":\"%s\",\"topico\":\"%s\",\"particion\":%s,\"offset\":%s,\"key\":\"%s\",\"eventId\":\"%s\",\"resultado\":\"%s\"}",
                Instant.now().toString(),
                nivel,
                grupo != null ? grupo : "N/A",
                topico,
                particion != null ? particion : -1,
                offset != null ? offset : -1,
                key != null ? key : "null",
                eventId != null ? eventId : "DESCONOCIDO",
                resultado
        );

        if ("ERROR".equals(nivel) || "WARN".equals(nivel)) {
            log.warn(linea);
        } else {
            log.info(linea);
        }

        try {
            Files.writeString(LOG_FILE, linea + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.error("No se pudo escribir en operacion.log: {}", e.getMessage());
        }
    }
}