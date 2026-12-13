CREATE TABLE pays (
    id BIGINT NOT NULL,
    uuid UUID NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    nom VARCHAR(100) NOT NULL,
    code VARCHAR(2) NOT NULL,
    indicatif_telephonique VARCHAR(10),

    CONSTRAINT pk_pays PRIMARY KEY (id),
    CONSTRAINT uk_pays_uuid UNIQUE (uuid),
    CONSTRAINT uk_pays_nom UNIQUE (nom),
    CONSTRAINT uk_pays_code UNIQUE (code)
);

CREATE TABLE regions (
    id BIGINT NOT NULL,
    uuid UUID NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    nom VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL,
    pays_uuid UUID NOT NULL,

    CONSTRAINT pk_regions PRIMARY KEY (id),
    CONSTRAINT uk_regions_uuid UNIQUE (uuid),
    CONSTRAINT uk_regions_code UNIQUE (code)
);

CREATE TABLE devises (
    id BIGINT NOT NULL,
    uuid UUID NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    code VARCHAR(3) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    symbole VARCHAR(10),
    nombre_decimales INTEGER NOT NULL,

    CONSTRAINT pk_devises PRIMARY KEY (id),
    CONSTRAINT uk_devises_uuid UNIQUE (uuid),
    CONSTRAINT uk_devises_code UNIQUE (code),
    CONSTRAINT uk_devises_nom UNIQUE (nom)
);

CREATE INDEX idx_regions_pays_uuid ON regions (pays_uuid);

INSERT INTO pays (
    id,
    uuid,
    version,
    nom,
    code,
    indicatif_telephonique
)
VALUES (
    nextval('xalispain_sequence'),
    'c4c8d8a4-7b4a-4e4f-9b4c-000000000001',
    0,
    'Sénégal',
    'SN',
    '+221'
);

INSERT INTO regions (
    id,
    uuid,
    version,
    nom,
    code,
    pays_uuid
)
VALUES (
    nextval('xalispain_sequence'),
    'c4c8d8a4-7b4a-4e4f-9b4c-000000000101',
    0,
    'Dakar',
    'DK',
    'c4c8d8a4-7b4a-4e4f-9b4c-000000000001'
);

INSERT INTO devises (
    id,
    uuid,
    version,
    code,
    nom,
    symbole,
    nombre_decimales
)
VALUES (
    nextval('xalispain_sequence'),
    'c4c8d8a4-7b4a-4e4f-9b4c-000000000201',
    0,
    'XOF',
    'Franc CFA BCEAO',
    'F CFA',
    0
);
