package com.hce.pacientes.service;

import com.hce.pacientes.dto.PacienteRequest;
import com.hce.pacientes.dto.PacienteResponse;
import com.hce.pacientes.exception.DuplicateResourceException;
import com.hce.pacientes.exception.ResourceNotFoundException;
import com.hce.pacientes.model.Paciente;
import com.hce.pacientes.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;

    @Override
    public PacienteResponse crear(PacienteRequest request) {
        if (pacienteRepository.existsByNumeroDocumento(request.numeroDocumento())) {
            throw new DuplicateResourceException(
                    "Ya existe un paciente con el numero de documento " + request.numeroDocumento());
        }
        Paciente paciente = Paciente.builder()
                .nombres(request.nombres())
                .apellidos(request.apellidos())
                .tipoDocumento(request.tipoDocumento())
                .numeroDocumento(request.numeroDocumento())
                .fechaNacimiento(request.fechaNacimiento())
                .genero(request.genero())
                .telefono(request.telefono())
                .email(request.email())
                .direccion(request.direccion())
                .build();
        return PacienteResponse.from(pacienteRepository.save(paciente));
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(UUID id) {
        return PacienteResponse.from(buscarOFallar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listarTodos() {
        return pacienteRepository.findAll().stream()
                .map(PacienteResponse::from)
                .toList();
    }

    @Override
    public PacienteResponse actualizar(UUID id, PacienteRequest request) {
        Paciente paciente = buscarOFallar(id);

        pacienteRepository.findByNumeroDocumento(request.numeroDocumento())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new DuplicateResourceException(
                            "Ya existe un paciente con el numero de documento " + request.numeroDocumento());
                });

        paciente.setNombres(request.nombres());
        paciente.setApellidos(request.apellidos());
        paciente.setTipoDocumento(request.tipoDocumento());
        paciente.setNumeroDocumento(request.numeroDocumento());
        paciente.setFechaNacimiento(request.fechaNacimiento());
        paciente.setGenero(request.genero());
        paciente.setTelefono(request.telefono());
        paciente.setEmail(request.email());
        paciente.setDireccion(request.direccion());

        return PacienteResponse.from(pacienteRepository.save(paciente));
    }

    @Override
    public void eliminar(UUID id) {
        Paciente paciente = buscarOFallar(id);
        pacienteRepository.delete(paciente);
    }

    private Paciente buscarOFallar(UUID id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con id " + id));
    }
}
