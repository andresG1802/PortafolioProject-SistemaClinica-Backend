package com.hce.recetas.service;

import com.hce.recetas.dto.CambioEstadoRecetaRequest;
import com.hce.recetas.dto.RecetaRequest;
import com.hce.recetas.dto.RecetaResponse;

import java.util.List;
import java.util.UUID;

public interface RecetaService {
    RecetaResponse prescribir(RecetaRequest request);
    RecetaResponse obtenerPorId(UUID id);
    List<RecetaResponse> historialDePaciente(UUID pacienteId);
    RecetaResponse cambiarEstado(UUID id, CambioEstadoRecetaRequest request);
}
