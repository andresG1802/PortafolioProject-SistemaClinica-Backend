package com.hce.expedientes.service;

import com.hce.expedientes.dto.EntradaExpedienteRequest;
import com.hce.expedientes.dto.EntradaExpedienteResponse;
import com.hce.expedientes.exception.ResourceNotFoundException;
import com.hce.expedientes.model.EntradaExpediente;
import com.hce.expedientes.repository.EntradaExpedienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpedienteServiceImpl implements ExpedienteService {

    private final EntradaExpedienteRepository entradaExpedienteRepository;

    @Override
    public EntradaExpedienteResponse agregarEntrada(EntradaExpedienteRequest request) {
        EntradaExpediente entrada = EntradaExpediente.builder()
                .pacienteId(request.pacienteId())
                .tipo(request.tipo())
                .contenido(request.contenido())
                .profesionalId(request.profesionalId())
                .entradaAnteriorId(request.entradaAnteriorId())
                .build();
        return EntradaExpedienteResponse.from(entradaExpedienteRepository.save(entrada));
    }

    @Override
    @Transactional(readOnly = true)
    public EntradaExpedienteResponse obtenerPorId(UUID id) {
        return entradaExpedienteRepository.findById(id)
                .map(EntradaExpedienteResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Entrada de expediente no encontrada con id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntradaExpedienteResponse> historialDePaciente(UUID pacienteId) {
        return entradaExpedienteRepository.findByPacienteIdOrderByCreadoEnAsc(pacienteId).stream()
                .map(EntradaExpedienteResponse::from)
                .toList();
    }
}
