package com.hce.recetas.service;

import com.hce.recetas.dto.CambioEstadoRecetaRequest;
import com.hce.recetas.dto.RecetaRequest;
import com.hce.recetas.dto.RecetaResponse;
import com.hce.recetas.exception.EstadoInvalidoException;
import com.hce.recetas.exception.ResourceNotFoundException;
import com.hce.recetas.model.EstadoReceta;
import com.hce.recetas.model.Receta;
import com.hce.recetas.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RecetaServiceImpl implements RecetaService {

    private final RecetaRepository recetaRepository;

    @Override
    public RecetaResponse prescribir(RecetaRequest request) {
        Receta receta = Receta.builder()
                .pacienteId(request.pacienteId())
                .profesionalId(request.profesionalId())
                .medicamento(request.medicamento())
                .dosis(request.dosis())
                .frecuencia(request.frecuencia())
                .duracionDias(request.duracionDias())
                .indicaciones(request.indicaciones())
                .build();
        return RecetaResponse.from(recetaRepository.save(receta));
    }

    @Override
    @Transactional(readOnly = true)
    public RecetaResponse obtenerPorId(UUID id) {
        return RecetaResponse.from(buscarOFallar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecetaResponse> historialDePaciente(UUID pacienteId) {
        return recetaRepository.findByPacienteIdOrderByCreatedAtDesc(pacienteId).stream()
                .map(RecetaResponse::from)
                .toList();
    }

    @Override
    public RecetaResponse cambiarEstado(UUID id, CambioEstadoRecetaRequest request) {
        Receta receta = buscarOFallar(id);
        if (receta.getEstado() == EstadoReceta.DISPENSADA || receta.getEstado() == EstadoReceta.ANULADA) {
            throw new EstadoInvalidoException(
                    "La receta ya esta en estado terminal (" + receta.getEstado() + ") y no puede cambiar de estado");
        }
        receta.setEstado(request.estado());
        return RecetaResponse.from(recetaRepository.save(receta));
    }

    private Receta buscarOFallar(UUID id) {
        return recetaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Receta no encontrada con id " + id));
    }
}
