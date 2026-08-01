package com.hce.citas.repository;

import com.hce.citas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface CitaRepository extends JpaRepository<Cita, UUID> {
    List<Cita> findByPacienteIdOrderByFechaHoraAsc(UUID pacienteId);
    boolean existsByProfesionalIdAndFechaHora(UUID profesionalId, LocalDateTime fechaHora);
}
