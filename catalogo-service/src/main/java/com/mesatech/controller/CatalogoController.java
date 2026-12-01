package com.mesatech.catalogo.controller;

import com.mesatech.catalogo.dto.*;
import com.mesatech.catalogo.model.*;
import com.mesatech.catalogo.repository.AuditoriaPrioridadRepository;
import com.mesatech.catalogo.service.CatalogoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;
    private final AuditoriaPrioridadRepository auditoriaRepository;

    @GetMapping("/categorias")
    public List<Categoria> listarCategorias() {
        return catalogoService.listarCategorias();
    }

    @PostMapping("/categorias")
    public ResponseEntity<Categoria> crearCategoria(@Valid @RequestBody CrearCategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearCategoria(request));
    }

    @GetMapping("/prioridades")
    public List<Prioridad> listarPrioridades() {
        return catalogoService.listarPrioridades();
    }

    @PostMapping("/prioridades")
    public ResponseEntity<Prioridad> crearPrioridad(@Valid @RequestBody CrearPrioridadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearPrioridad(request));
    }

    @PutMapping("/prioridades/{id}/nombre")
    public ResponseEntity<Prioridad> cambiarNombrePrioridad(
            @PathVariable Long id,
            @Valid @RequestBody CambiarNombrePrioridadRequest request) {
        return ResponseEntity.ok(catalogoService.cambiarNombrePrioridad(id, request.getNombreNuevo()));
    }

    @GetMapping("/prioridades/auditoria")
    public List<AuditoriaPrioridad> listarAuditoria() {
        return auditoriaRepository.findAll();
    }

    // Endpoint auxiliar para inyectar los JSON valido/invalido en la demo en vivo
    @PostMapping("/prioridades/eventos/raw")
    public ResponseEntity<String> inyectarEventoRaw(
            @RequestParam(defaultValue = "3") String key,
            @RequestBody String rawJson) {
        catalogoService.publicarRawJson(key, rawJson);
        return ResponseEntity.accepted().body("Evento publicado en Kafka con key=" + key);
    }
}