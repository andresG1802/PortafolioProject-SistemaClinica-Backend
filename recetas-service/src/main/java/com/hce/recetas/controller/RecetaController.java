package com.hce.recetas.controller;

import com.hce.recetas.dto.CambioEstadoRecetaRequest;
import com.hce.recetas.dto.RecetaRequest;
import com.hce.recetas.dto.RecetaResponse;
import com.hce.recetas.service.RecetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * No expone DELETE: una receta erronea se anula (estado ANULADA), no se borra,
 * para conservar el historial de prescripciones.
 */
@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class RecetaController {

    private final RecetaService recetaService;

    @PostMapping
    public ResponseEntity<RecetaResponse> prescribir(@Valid @RequestBody RecetaRequest request) {
        RecetaResponse creada = recetaService.prescribir(request);
        return ResponseEntity.created(URI.create("/api/recetas/" + creada.id())).body(creada);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecetaResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(recetaService.obtenerPorId(id));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<RecetaResponse>> historialDePaciente(@PathVariable UUID pacienteId) {
        return ResponseEntity.ok(recetaService.historialDePaciente(pacienteId));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<RecetaResponse> cambiarEstado(@PathVariable UUID id,
                                                         @Valid @RequestBody CambioEstadoRecetaRequest request) {
        return ResponseEntity.ok(recetaService.cambiarEstado(id, request));
    }
}
