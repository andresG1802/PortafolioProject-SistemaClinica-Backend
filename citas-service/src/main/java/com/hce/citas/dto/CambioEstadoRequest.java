package com.hce.citas.dto;

import com.hce.citas.model.EstadoCita;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(
        @NotNull EstadoCita estado
) {
}
