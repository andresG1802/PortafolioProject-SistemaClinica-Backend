package com.hce.expedientes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entrada de un expediente clinico. Es append-only: una vez creada nunca se
 * modifica ni se borra, para preservar la trazabilidad legal del historial.
 * Cualquier correccion se registra como una NUEVA entrada que referencia la anterior.
 */
@Entity
@Table(name = "entradas_expediente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class EntradaExpediente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEntrada tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "profesional_id", nullable = false)
    private UUID profesionalId;

    @Column(name = "entrada_anterior_id")
    private UUID entradaAnteriorId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @PrePersist
    void onCreate() {
        this.creadoEn = LocalDateTime.now();
    }
}
