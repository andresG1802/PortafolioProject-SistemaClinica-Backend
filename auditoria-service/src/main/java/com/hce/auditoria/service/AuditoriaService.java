package com.hce.auditoria.service;

import com.hce.auditoria.dto.RegistroAuditoriaRequest;
import com.hce.auditoria.dto.RegistroAuditoriaResponse;

import java.util.List;
import java.util.UUID;

public interface AuditoriaService {
    RegistroAuditoriaResponse registrar(RegistroAuditoriaRequest request);
    RegistroAuditoriaResponse obtenerPorId(UUID id);
    List<RegistroAuditoriaResponse> historialDeEntidad(String entidadId);
    List<RegistroAuditoriaResponse> historialDeServicio(String servicioOrigen);
}
