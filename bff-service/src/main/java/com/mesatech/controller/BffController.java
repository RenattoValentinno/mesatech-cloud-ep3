package com.mesatech.bff.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class BffController {

    private final RestClient restClient;
    private final String catalogoUrl;
    private final String solicitudesUrl;

    public BffController(
            @Value("${app.services.catalogo-url}") String catalogoUrl,
            @Value("${app.services.solicitudes-url}") String solicitudesUrl) {
        this.restClient = RestClient.create();
        this.catalogoUrl = catalogoUrl;
        this.solicitudesUrl = solicitudesUrl;
    }

    @GetMapping("/public/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "bff-service");
    }

    @GetMapping("/v1/me")
    public Map<String, Object> usuarioActual(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "subject", jwt.getSubject(),
                "name", jwt.getClaimAsString("name") != null ? jwt.getClaimAsString("name") : "Usuario",
                "preferred_username", jwt.getClaimAsString("preferred_username") != null ? jwt.getClaimAsString("preferred_username") : ""
        );
    }

    // --- Rutas hacia catalogo-service ---
    @GetMapping("/v1/categorias")
    public ResponseEntity<String> listarCategorias() {
        return forwardGet(catalogoUrl + "/api/v1/categorias");
    }

    @PostMapping("/v1/categorias")
    public ResponseEntity<String> crearCategoria(@RequestBody String body) {
        return forwardPost(catalogoUrl + "/api/v1/categorias", body);
    }

    @GetMapping("/v1/prioridades")
    public ResponseEntity<String> listarPrioridades() {
        return forwardGet(catalogoUrl + "/api/v1/prioridades");
    }

    @PostMapping("/v1/prioridades")
    public ResponseEntity<String> crearPrioridad(@RequestBody String body) {
        return forwardPost(catalogoUrl + "/api/v1/prioridades", body);
    }

    @PutMapping("/v1/prioridades/{id}/nombre")
    public ResponseEntity<String> cambiarNombrePrioridad(@PathVariable Long id, @RequestBody String body) {
        return restClient.put()
                .uri(catalogoUrl + "/api/v1/prioridades/" + id + "/nombre")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/v1/prioridades/auditoria")
    public ResponseEntity<String> listarAuditoriaPrioridades() {
        return forwardGet(catalogoUrl + "/api/v1/prioridades/auditoria");
    }

    // --- Rutas hacia solicitudes-service (v1 y v2) ---
    @GetMapping("/v1/solicitudes")
    public ResponseEntity<String> listarSolicitudesV1() {
        return forwardGet(solicitudesUrl + "/api/v1/solicitudes");
    }

    @GetMapping("/v2/solicitudes")
    public ResponseEntity<String> listarSolicitudesV2() {
        return forwardGet(solicitudesUrl + "/api/v2/solicitudes");
    }

    @PostMapping("/v1/solicitudes")
    public ResponseEntity<String> crearSolicitud(@RequestBody String body) {
        return forwardPost(solicitudesUrl + "/api/v1/solicitudes", body);
    }

    @PatchMapping("/v1/solicitudes/{id}/estado")
    public ResponseEntity<String> cambiarEstadoSolicitud(@PathVariable Long id, @RequestBody String body) {
        return restClient.patch()
                .uri(solicitudesUrl + "/api/v1/solicitudes/" + id + "/estado")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    @GetMapping("/v1/solicitudes/categorias-sincronizadas")
    public ResponseEntity<String> listarCategoriasSincronizadas() {
        return forwardGet(solicitudesUrl + "/api/v1/solicitudes/categorias-sincronizadas");
    }

    @GetMapping("/v1/solicitudes/seguimiento")
    public ResponseEntity<String> listarSeguimiento() {
        return forwardGet(solicitudesUrl + "/api/v1/solicitudes/seguimiento");
    }

    @GetMapping("/v1/solicitudes/{id}/historial-estado")
    public ResponseEntity<String> listarHistorialEstado(@PathVariable Long id) {
        return forwardGet(solicitudesUrl + "/api/v1/solicitudes/" + id + "/historial-estado");
    }

    private ResponseEntity<String> forwardGet(String url) {
        return restClient.get()
                .uri(url)
                .retrieve()
                .toEntity(String.class);
    }

    private ResponseEntity<String> forwardPost(String url, String body) {
        return restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(String.class);
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<String> handleDownstreamError(RestClientResponseException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ex.getResponseBodyAsString());
    }
}