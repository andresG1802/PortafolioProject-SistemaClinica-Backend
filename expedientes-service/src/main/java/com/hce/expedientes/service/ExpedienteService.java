package com.hce.expedientes.service;

import com.hce.expedientes.dto.EntradaExpedienteRequest;
import com.hce.expedientes.dto.EntradaExpedienteResponse;

import java.util.List;
import java.util.UUID;

public interface ExpedienteService {
    EntradaExpedienteResponse agregarEntrada(EntradaExpedienteRequest request);
    EntradaExpedienteResponse obtenerPorId(UUID id);
    List<EntradaExpedienteResponse> historialDePaciente(UUID pacienteId);
}
