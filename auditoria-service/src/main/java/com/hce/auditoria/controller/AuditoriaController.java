package com.hce.auditoria.controller;

import com.hce.auditoria.dto.RegistroAuditoriaRequest;
import com.hce.auditoria.dto.RegistroAuditoriaResponse;
import com.hce.auditoria.service.AuditoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * No expone PUT ni DELETE: un registro de auditoria es append-only, editar o
 * borrar un log de auditoria le quita todo su valor probatorio.
 */
@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @PostMapping
    public ResponseEntity<RegistroAuditoriaResponse> registrar(@Valid @RequestBody RegistroAuditoriaRequest request) {
        RegistroAuditoriaResponse creado = auditoriaService.registrar(request);
        return ResponseEntity.created(URI.create("/api/auditoria/" + creado.id())).body(creado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroAuditoriaResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(auditoriaService.obtenerPorId(id));
    }

    @GetMapping("/entidad/{entidadId}")
    public ResponseEntity<List<RegistroAuditoriaResponse>> historialDeEntidad(@PathVariable String entidadId) {
        return ResponseEntity.ok(auditoriaService.historialDeEntidad(entidadId));
    }

    @GetMapping("/servicio/{servicioOrigen}")
    public ResponseEntity<List<RegistroAuditoriaResponse>> historialDeServicio(@PathVariable String servicioOrigen) {
        return ResponseEntity.ok(auditoriaService.historialDeServicio(servicioOrigen));
    }
}
