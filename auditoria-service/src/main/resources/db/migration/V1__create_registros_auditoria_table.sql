CREATE TABLE registros_auditoria (
    id                 UUID PRIMARY KEY,
    servicio_origen    VARCHAR(100) NOT NULL,
    entidad_afectada   VARCHAR(100) NOT NULL,
    entidad_id         VARCHAR(100) NOT NULL,
    accion             VARCHAR(20) NOT NULL,
    usuario_id         VARCHAR(150) NOT NULL,
    detalle            VARCHAR(500),
    creado_en          TIMESTAMP NOT NULL
);

CREATE INDEX idx_registros_auditoria_entidad_id ON registros_auditoria (entidad_id);
CREATE INDEX idx_registros_auditoria_servicio_origen ON registros_auditoria (servicio_origen);

-- Append-only por diseno: no hay UPDATE ni DELETE permitidos a nivel de aplicacion.
