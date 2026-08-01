package com.hce.citas.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CitaRequest(
        @NotNull UUID pacienteId,
        @NotNull UUID profesionalId,
        @NotNull @Future LocalDateTime fechaHora,
        @NotBlank String motivo,
        String notas
) {
}
