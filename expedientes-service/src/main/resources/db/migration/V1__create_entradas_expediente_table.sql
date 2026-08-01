CREATE TABLE entradas_expediente (
    id                  UUID PRIMARY KEY,
    paciente_id         UUID NOT NULL,
    tipo                VARCHAR(30) NOT NULL,
    contenido           TEXT NOT NULL,
    profesional_id      UUID NOT NULL,
    entrada_anterior_id UUID,
    creado_en           TIMESTAMP NOT NULL
);

CREATE INDEX idx_entradas_expediente_paciente_id ON entradas_expediente (paciente_id);

-- Append-only por diseno: no hay UPDATE ni DELETE permitidos a nivel de aplicacion.
-- Esta regla se puede reforzar a nivel de base de datos revocando esos privilegios
-- al usuario de la aplicacion una vez el esquema este estable.
