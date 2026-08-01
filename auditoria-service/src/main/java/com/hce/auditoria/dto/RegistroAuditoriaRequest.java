package com.hce.auditoria.dto;

import com.hce.auditoria.model.AccionAuditoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroAuditoriaRequest(
        @NotBlank String servicioOrigen,
        @NotBlank String entidadAfectada,
        @NotBlank String entidadId,
        @NotNull AccionAuditoria accion,
        @NotBlank String usuarioId,
        String detalle
) {
}
