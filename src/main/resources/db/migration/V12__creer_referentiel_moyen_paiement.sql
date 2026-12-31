-- ================================================================
-- VXX__creer_referentiel_moyen_paiement.sql
-- ================================================================

CREATE TABLE moyen_paiement (
    id BIGINT NOT NULL,
    uuid UUID NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,

    created_by UUID,
    updated_by UUID,

    deleted_by UUID,
    deleted_at TIMESTAMP,

    record_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    code VARCHAR(50) NOT NULL,
    libelle VARCHAR(100) NOT NULL,
    description VARCHAR(255),

    CONSTRAINT pk_moyen_paiement
        PRIMARY KEY (id),

    CONSTRAINT uk_moyen_paiement_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_moyen_paiement_code
        UNIQUE (code),

    CONSTRAINT ck_moyen_paiement_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

INSERT INTO moyen_paiement (
    id,
    uuid,
    version,
    created_at,
    updated_at,
    record_status,
    code,
    libelle,
    description
)
VALUES
(
     nextval('xalispain_sequence'),
    '2f8f2b3e-0d6e-4c6f-9a2b-1e5c8d7a1001',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'ESPECE',
    'Espèces',
    'Paiement en espèces'
),
(
     nextval('xalispain_sequence'),
    '2f8f2b3e-0d6e-4c6f-9a2b-1e5c8d7a1002',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'WAVE',
    'Wave',
    'Paiement par Wave'
),
(
     nextval('xalispain_sequence'),
    '2f8f2b3e-0d6e-4c6f-9a2b-1e5c8d7a1003',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'ORANGE_MONEY',
    'Orange Money',
    'Paiement par Orange Money'
);
