package com.hce.pacientes.dto;

import com.hce.pacientes.model.Genero;
import com.hce.pacientes.model.Paciente;
import com.hce.pacientes.model.TipoDocumento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record PacienteResponse(
        UUID id,
        String nombres,
        String apellidos,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        LocalDate fechaNacimiento,
        Genero genero,
        String telefono,
        String email,
        String direccion,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PacienteResponse from(Paciente p) {
        return new PacienteResponse(
                p.getId(),
                p.getNombres(),
                p.getApellidos(),
                p.getTipoDocumento(),
                p.getNumeroDocumento(),
                p.getFechaNacimiento(),
                p.getGenero(),
                p.getTelefono(),
                p.getEmail(),
                p.getDireccion(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
