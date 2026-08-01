package com.hce.recetas.dto;

import com.hce.recetas.model.EstadoReceta;
import com.hce.recetas.model.Receta;

import java.time.LocalDateTime;
import java.util.UUID;

public record RecetaResponse(
        UUID id,
        UUID pacienteId,
        UUID profesionalId,
        String medicamento,
        String dosis,
        String frecuencia,
        Integer duracionDias,
        String indicaciones,
        EstadoReceta estado,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RecetaResponse from(Receta r) {
        return new RecetaResponse(
                r.getId(),
                r.getPacienteId(),
                r.getProfesionalId(),
                r.getMedicamento(),
                r.getDosis(),
                r.getFrecuencia(),
                r.getDuracionDias(),
                r.getIndicaciones(),
                r.getEstado(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
