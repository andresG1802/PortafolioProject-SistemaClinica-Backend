package com.hce.recetas.dto;

import com.hce.recetas.model.EstadoReceta;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRecetaRequest(
        @NotNull EstadoReceta estado
) {
}
