package com.hce.auditoria.service;

import com.hce.auditoria.dto.RegistroAuditoriaRequest;
import com.hce.auditoria.dto.RegistroAuditoriaResponse;
import com.hce.auditoria.exception.ResourceNotFoundException;
import com.hce.auditoria.model.RegistroAuditoria;
import com.hce.auditoria.repository.RegistroAuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditoriaServiceImpl implements AuditoriaService {

    private final RegistroAuditoriaRepository registroAuditoriaRepository;

    @Override
    public RegistroAuditoriaResponse registrar(RegistroAuditoriaRequest request) {
        RegistroAuditoria registro = RegistroAuditoria.builder()
                .servicioOrigen(request.servicioOrigen())
                .entidadAfectada(request.entidadAfectada())
                .entidadId(request.entidadId())
                .accion(request.accion())
                .usuarioId(request.usuarioId())
                .detalle(request.detalle())
                .build();
        return RegistroAuditoriaResponse.from(registroAuditoriaRepository.save(registro));
    }

    @Override
    @Transactional(readOnly = true)
    public RegistroAuditoriaResponse obtenerPorId(UUID id) {
        return registroAuditoriaRepository.findById(id)
                .map(RegistroAuditoriaResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de auditoria no encontrado con id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroAuditoriaResponse> historialDeEntidad(String entidadId) {
        return registroAuditoriaRepository.findByEntidadIdOrderByCreadoEnAsc(entidadId).stream()
                .map(RegistroAuditoriaResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistroAuditoriaResponse> historialDeServicio(String servicioOrigen) {
        return registroAuditoriaRepository.findByServicioOrigenOrderByCreadoEnDesc(servicioOrigen).stream()
                .map(RegistroAuditoriaResponse::from)
                .toList();
    }
}
