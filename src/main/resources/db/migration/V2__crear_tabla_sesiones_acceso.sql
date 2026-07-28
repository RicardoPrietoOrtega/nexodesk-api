CREATE TABLE sesiones_acceso (
    jti UUID PRIMARY KEY,
    usuario_id UUID NOT NULL,
    emitido_en TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    expira_en TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    revocado_en TIMESTAMP(6) WITH TIME ZONE,

    CONSTRAINT fk_sesiones_acceso_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id),

    CONSTRAINT ck_sesiones_acceso_expiracion
        CHECK (expira_en > emitido_en),

    CONSTRAINT ck_sesiones_acceso_revocacion
        CHECK (
            revocado_en IS NULL
            OR revocado_en >= emitido_en
        )
);

CREATE INDEX idx_sesiones_acceso_usuario_id
    ON sesiones_acceso (usuario_id);

CREATE INDEX idx_sesiones_acceso_expira_en
    ON sesiones_acceso (expira_en);
