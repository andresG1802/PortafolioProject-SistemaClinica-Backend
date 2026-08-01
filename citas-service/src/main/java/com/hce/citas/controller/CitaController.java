package com.hce.citas.controller;

import com.hce.citas.dto.CambioEstadoRequest;
import com.hce.citas.dto.CitaRequest;
import com.hce.citas.dto.CitaResponse;
import com.hce.citas.service.CitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * No expone DELETE: cancelar una cita es un cambio de estado (CANCELADA),
 * no un borrado, para conservar el historial de agendamiento.
 */
@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping
    public ResponseEntity<CitaResponse> agendar(@Valid @RequestBody CitaRequest request) {
        CitaResponse creada = citaService.agendar(request);
        return ResponseEntity.created(URI.create("/api/citas/" + creada.id())).body(creada);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitaResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(citaService.obtenerPorId(id));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<CitaResponse>> historialDePaciente(@PathVariable UUID pacienteId) {
        return ResponseEntity.ok(citaService.historialDePaciente(pacienteId));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<CitaResponse> cambiarEstado(@PathVariable UUID id,
                                                       @Valid @RequestBody CambioEstadoRequest request) {
        return ResponseEntity.ok(citaService.cambiarEstado(id, request));
    }
}
