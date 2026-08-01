package com.hce.pacientes.dto;

import com.hce.pacientes.model.Genero;
import com.hce.pacientes.model.TipoDocumento;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record PacienteRequest(
        @NotBlank String nombres,
        @NotBlank String apellidos,
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank String numeroDocumento,
        @NotNull @Past LocalDate fechaNacimiento,
        @NotNull Genero genero,
        String telefono,
        @Email String email,
        String direccion
) {
}
