package com.hce.auditoria.dto;

import com.hce.auditoria.model.AccionAuditoria;
import com.hce.auditoria.model.RegistroAuditoria;

import java.time.LocalDateTime;
import java.util.UUID;

public record RegistroAuditoriaResponse(
        UUID id,
        String servicioOrigen,
        String entidadAfectada,
        String entidadId,
        AccionAuditoria accion,
        String usuarioId,
        String detalle,
        LocalDateTime creadoEn
) {
    public static RegistroAuditoriaResponse from(RegistroAuditoria r) {
        return new RegistroAuditoriaResponse(
                r.getId(),
                r.getServicioOrigen(),
                r.getEntidadAfectada(),
                r.getEntidadId(),
                r.getAccion(),
                r.getUsuarioId(),
                r.getDetalle(),
                r.getCreadoEn()
        );
    }
}
