package com.hce.expedientes.repository;

import com.hce.expedientes.model.EntradaExpediente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EntradaExpedienteRepository extends JpaRepository<EntradaExpediente, UUID> {
    List<EntradaExpediente> findByPacienteIdOrderByCreadoEnAsc(UUID pacienteId);
}
