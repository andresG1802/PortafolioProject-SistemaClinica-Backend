package com.hce.recetas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RecetaRequest(
        @NotNull UUID pacienteId,
        @NotNull UUID profesionalId,
        @NotBlank String medicamento,
        @NotBlank String dosis,
        @NotBlank String frecuencia,
        @NotNull @Min(1) Integer duracionDias,
        String indicaciones
) {
}
