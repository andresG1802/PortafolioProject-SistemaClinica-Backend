CREATE TABLE citas (
    id              UUID PRIMARY KEY,
    paciente_id     UUID NOT NULL,
    profesional_id  UUID NOT NULL,
    fecha_hora      TIMESTAMP NOT NULL,
    motivo          VARCHAR(255) NOT NULL,
    estado          VARCHAR(20) NOT NULL,
    notas           VARCHAR(500),
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL,
    CONSTRAINT uk_citas_profesional_fecha_hora UNIQUE (profesional_id, fecha_hora)
);

CREATE INDEX idx_citas_paciente_id ON citas (paciente_id);
