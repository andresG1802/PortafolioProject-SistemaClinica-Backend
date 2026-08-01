package com.hce.expedientes.dto;

import com.hce.expedientes.model.TipoEntrada;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EntradaExpedienteRequest(
        @NotNull UUID pacienteId,
        @NotNull TipoEntrada tipo,
        @NotBlank String contenido,
        @NotNull UUID profesionalId,
        UUID entradaAnteriorId
) {
}
