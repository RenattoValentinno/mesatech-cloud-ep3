package com.mesatech.solicitudes.controller;

import com.mesatech.solicitudes.dto.*;
import com.mesatech.solicitudes.model.*;
import com.mesatech.solicitudes.repository.*;
import com.mesatech.solicitudes.service.SolicitudService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;
    private final CategoriaReplicaRepository categoriaReplicaRepository;
    private final SeguimientoSolicitudRepository seguimientoRepository;
    private final HistorialEstadoRepository historialEstadoRepository;

    @Value("${app.kafka.topics.solicitudes-creadas}")
    private String topicoCreadas;

    @Value("${app.kafka.topics.solicitudes-estado}")
    private String topicoEstado;

    // --- Endpoints v1 ---
    @GetMapping("/v1/solicitudes")
    public List<Solicitud> listarSolicitudesV1() {
        return solicitudService.listarSolicitudesV1();
    }

    @PostMapping("/v1/solicitudes")
    public ResponseEntity<Solicitud> crearSolicitud(@Valid @RequestBody CrearSolicitudRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudService.crearSolicitud(request));
    }

    @PatchMapping("/v1/solicitudes/{id}/estado")
    public ResponseEntity<Solicitud> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(solicitudService.cambiarEstado(id, request.getEstadoNuevo()));
    }

    // --- Endpoint v2 (Continuidad v1/v2) ---
    @GetMapping("/v2/solicitudes")
    public List<SolicitudV2Response> listarSolicitudesV2() {
        return solicitudService.listarSolicitudesV2();
    }

    // --- Consultas de auditoria y sincronizacion ---
    @GetMapping("/v1/solicitudes/categorias-sincronizadas")
    public List<CategoriaReplica> listarCategoriasSincronizadas() {
        return categoriaReplicaRepository.findAll();
    }

    @GetMapping("/v1/solicitudes/seguimiento")
    public List<SeguimientoSolicitud> listarSeguimiento() {
        return seguimientoRepository.findAll();
    }

    @GetMapping("/v1/solicitudes/{id}/historial-estado")
    public List<HistorialEstadoSolicitud> listarHistorialPorSolicitud(@PathVariable Long id) {
        return historialEstadoRepository.findBySolicitudIdOrderByOffsetKafkaAsc(id);
    }

    // --- Endpoints auxiliares para pruebas en vivo (JSON y Lote de Consumer Lag) ---
    @PostMapping("/v1/solicitudes/eventos/creadas/raw")
    public ResponseEntity<String> inyectarEventoCreadaRaw(
            @RequestParam(defaultValue = "101") String key,
            @RequestBody String rawJson) {
        solicitudService.publicarRawJson(topicoCreadas, key, rawJson);
        return ResponseEntity.accepted().body("Evento publicado en " + topicoCreadas + " con key=" + key);
    }

    @PostMapping("/v1/solicitudes/eventos/estado/raw")
    public ResponseEntity<String> inyectarEventoEstadoRaw(
            @RequestParam(defaultValue = "101") String key,
            @RequestBody String rawJson) {
        solicitudService.publicarRawJson(topicoEstado, key, rawJson);
        return ResponseEntity.accepted().body("Evento publicado en " + topicoEstado + " con key=" + key);
    }

    @PostMapping("/v1/solicitudes/eventos/lote")
    public ResponseEntity<String> dispararLoteLag(@RequestParam(defaultValue = "60") int cantidad) {
        solicitudService.publicarLoteLag(cantidad);
        return ResponseEntity.accepted().body("Lote de " + cantidad + " eventos publicado en " + topicoCreadas);
    }
}