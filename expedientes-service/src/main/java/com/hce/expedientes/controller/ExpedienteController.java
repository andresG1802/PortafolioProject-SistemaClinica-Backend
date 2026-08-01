package com.hce.expedientes.controller;

import com.hce.expedientes.dto.EntradaExpedienteRequest;
import com.hce.expedientes.dto.EntradaExpedienteResponse;
import com.hce.expedientes.service.ExpedienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * No expone PUT ni DELETE a proposito: el expediente clinico es append-only,
 * cualquier correccion se registra como una nueva entrada (ver entradaAnteriorId).
 */
@RestController
@RequestMapping("/api/expedientes")
@RequiredArgsConstructor
public class ExpedienteController {

    private final ExpedienteService expedienteService;

    @PostMapping
    public ResponseEntity<EntradaExpedienteResponse> agregarEntrada(@Valid @RequestBody EntradaExpedienteRequest request) {
        EntradaExpedienteResponse creada = expedienteService.agregarEntrada(request);
        return ResponseEntity.created(URI.create("/api/expedientes/" + creada.id())).body(creada);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntradaExpedienteResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(expedienteService.obtenerPorId(id));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<EntradaExpedienteResponse>> historialDePaciente(@PathVariable UUID pacienteId) {
        return ResponseEntity.ok(expedienteService.historialDePaciente(pacienteId));
    }
}
