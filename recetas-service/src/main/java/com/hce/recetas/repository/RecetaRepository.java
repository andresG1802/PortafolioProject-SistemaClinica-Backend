package com.hce.recetas.repository;

import com.hce.recetas.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RecetaRepository extends JpaRepository<Receta, UUID> {
    List<Receta> findByPacienteIdOrderByCreatedAtDesc(UUID pacienteId);
}
