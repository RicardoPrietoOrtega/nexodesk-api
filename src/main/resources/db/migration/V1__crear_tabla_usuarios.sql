CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    contrasena_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_usuarios_correo UNIQUE (correo),

    CONSTRAINT ck_usuarios_correo_minusculas
        CHECK (correo = LOWER(correo)),

    CONSTRAINT ck_usuarios_rol
        CHECK (
            rol IN (
                'SOLICITANTE',
                'AGENTE',
                'ADMINISTRADOR'
            )
        )
);
