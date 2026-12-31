SET search_path TO xalispain;

-- ============================================================
-- CAISSES PHYSIQUES
-- ============================================================

CREATE TABLE caisse_physique (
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

    boulangerie_uuid UUID NOT NULL,

    code VARCHAR(50) NOT NULL,
    nom VARCHAR(100) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    principale BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_caisse_physique
        PRIMARY KEY (id),

    CONSTRAINT uk_caisse_physique_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_caisse_physique_boulangerie_code
        UNIQUE (
            boulangerie_uuid,
            code
        )
);


-- ============================================================
-- MOYENS DE PAIEMENT PAR BOULANGERIE
-- ============================================================

CREATE TABLE moyen_paiement_boulangerie (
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

    boulangerie_uuid UUID NOT NULL,

    moyen_paiement_uuid UUID NOT NULL,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_moyen_paiement_boulangerie
        PRIMARY KEY (id),

    CONSTRAINT uk_moyen_paiement_boulangerie_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_moyen_paiement_boulangerie
        UNIQUE (
            boulangerie_uuid,
            moyen_paiement_uuid
        ),

    CONSTRAINT fk_moyen_paiement_boulangerie_moyen_paiement
        FOREIGN KEY (moyen_paiement_uuid)
        REFERENCES moyen_paiement (uuid)
);
