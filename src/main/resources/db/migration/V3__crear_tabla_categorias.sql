CREATE TABLE categorias (
    id UUID PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(500),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP(6) WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP(6) WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT ck_categorias_nombre
        CHECK (
            nombre = BTRIM(nombre)
            AND LENGTH(nombre) > 0
        ),

    CONSTRAINT ck_categorias_descripcion
        CHECK (
            descripcion IS NULL
            OR (
                descripcion = BTRIM(descripcion)
                AND LENGTH(descripcion) > 0
            )
        )
);

CREATE UNIQUE INDEX uq_categorias_nombre_normalizado
    ON categorias (LOWER(nombre));

CREATE INDEX idx_categorias_activo
    ON categorias (activo);
