CREATE TABLE pacientes (
    id              UUID PRIMARY KEY,
    nombres         VARCHAR(150) NOT NULL,
    apellidos       VARCHAR(150) NOT NULL,
    tipo_documento  VARCHAR(30)  NOT NULL,
    numero_documento VARCHAR(30) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    genero          VARCHAR(20)  NOT NULL,
    telefono        VARCHAR(30),
    email           VARCHAR(150),
    direccion       VARCHAR(255),
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL,
    CONSTRAINT uk_pacientes_numero_documento UNIQUE (numero_documento)
);

CREATE INDEX idx_pacientes_apellidos ON pacientes (apellidos);
