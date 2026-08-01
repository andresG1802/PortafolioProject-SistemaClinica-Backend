CREATE TABLE recetas (
    id              UUID PRIMARY KEY,
    paciente_id     UUID NOT NULL,
    profesional_id  UUID NOT NULL,
    medicamento     VARCHAR(150) NOT NULL,
    dosis           VARCHAR(100) NOT NULL,
    frecuencia      VARCHAR(100) NOT NULL,
    duracion_dias   INTEGER NOT NULL,
    indicaciones    VARCHAR(500),
    estado          VARCHAR(20) NOT NULL,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);

CREATE INDEX idx_recetas_paciente_id ON recetas (paciente_id);
