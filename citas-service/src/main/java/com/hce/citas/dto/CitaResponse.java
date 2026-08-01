package com.hce.citas.dto;

import com.hce.citas.model.Cita;
import com.hce.citas.model.EstadoCita;

import java.time.LocalDateTime;
import java.util.UUID;

public record CitaResponse(
        UUID id,
        UUID pacienteId,
        UUID profesionalId,
        LocalDateTime fechaHora,
        String motivo,
        EstadoCita estado,
        String notas,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CitaResponse from(Cita c) {
        return new CitaResponse(
                c.getId(),
                c.getPacienteId(),
                c.getProfesionalId(),
                c.getFechaHora(),
                c.getMotivo(),
                c.getEstado(),
                c.getNotas(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
