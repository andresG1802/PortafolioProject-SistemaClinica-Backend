package com.hce.citas.service;

import com.hce.citas.dto.CambioEstadoRequest;
import com.hce.citas.dto.CitaRequest;
import com.hce.citas.dto.CitaResponse;
import com.hce.citas.exception.CitaConflictException;
import com.hce.citas.exception.ResourceNotFoundException;
import com.hce.citas.model.Cita;
import com.hce.citas.repository.CitaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;

    @Override
    public CitaResponse agendar(CitaRequest request) {
        if (citaRepository.existsByProfesionalIdAndFechaHora(request.profesionalId(), request.fechaHora())) {
            throw new CitaConflictException(
                    "El profesional ya tiene una cita agendada en ese horario: " + request.fechaHora());
        }
        Cita cita = Cita.builder()
                .pacienteId(request.pacienteId())
                .profesionalId(request.profesionalId())
                .fechaHora(request.fechaHora())
                .motivo(request.motivo())
                .notas(request.notas())
                .build();
        return CitaResponse.from(citaRepository.save(cita));
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(UUID id) {
        return CitaResponse.from(buscarOFallar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> historialDePaciente(UUID pacienteId) {
        return citaRepository.findByPacienteIdOrderByFechaHoraAsc(pacienteId).stream()
                .map(CitaResponse::from)
                .toList();
    }

    @Override
    public CitaResponse cambiarEstado(UUID id, CambioEstadoRequest request) {
        Cita cita = buscarOFallar(id);
        cita.setEstado(request.estado());
        return CitaResponse.from(citaRepository.save(cita));
    }

    private Cita buscarOFallar(UUID id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con id " + id));
    }
}
