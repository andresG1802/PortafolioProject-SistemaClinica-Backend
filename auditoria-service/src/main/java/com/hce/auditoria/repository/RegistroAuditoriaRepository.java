package com.hce.auditoria.repository;

import com.hce.auditoria.model.RegistroAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, UUID> {
    List<RegistroAuditoria> findByEntidadIdOrderByCreadoEnAsc(String entidadId);
    List<RegistroAuditoria> findByServicioOrigenOrderByCreadoEnDesc(String servicioOrigen);
}
