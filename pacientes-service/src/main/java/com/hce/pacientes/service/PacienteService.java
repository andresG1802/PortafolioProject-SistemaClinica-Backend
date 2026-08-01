package com.hce.pacientes.service;

import com.hce.pacientes.dto.PacienteRequest;
import com.hce.pacientes.dto.PacienteResponse;

import java.util.List;
import java.util.UUID;

public interface PacienteService {
    PacienteResponse crear(PacienteRequest request);
    PacienteResponse obtenerPorId(UUID id);
    List<PacienteResponse> listarTodos();
    PacienteResponse actualizar(UUID id, PacienteRequest request);
    void eliminar(UUID id);
}
