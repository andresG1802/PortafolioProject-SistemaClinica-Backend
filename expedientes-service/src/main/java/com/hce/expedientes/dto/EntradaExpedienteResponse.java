package com.hce.expedientes.dto;

import com.hce.expedientes.model.EntradaExpediente;
import com.hce.expedientes.model.TipoEntrada;

import java.time.LocalDateTime;
import java.util.UUID;

public record EntradaExpedienteResponse(
        UUID id,
        UUID pacienteId,
        TipoEntrada tipo,
        String contenido,
        UUID profesionalId,
        UUID entradaAnteriorId,
        LocalDateTime creadoEn
) {
    public static EntradaExpedienteResponse from(EntradaExpediente e) {
        return new EntradaExpedienteResponse(
                e.getId(),
                e.getPacienteId(),
                e.getTipo(),
                e.getContenido(),
                e.getProfesionalId(),
                e.getEntradaAnteriorId(),
                e.getCreadoEn()
        );
    }
}
