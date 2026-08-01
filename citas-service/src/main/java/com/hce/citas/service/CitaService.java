package com.hce.citas.service;

import com.hce.citas.dto.CambioEstadoRequest;
import com.hce.citas.dto.CitaRequest;
import com.hce.citas.dto.CitaResponse;

import java.util.List;
import java.util.UUID;

public interface CitaService {
    CitaResponse agendar(CitaRequest request);
    CitaResponse obtenerPorId(UUID id);
    List<CitaResponse> historialDePaciente(UUID pacienteId);
    CitaResponse cambiarEstado(UUID id, CambioEstadoRequest request);
}
