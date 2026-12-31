SET search_path TO xalispain;

-- ============================================================
-- LOTS DE PRODUCTION
-- ============================================================

CREATE TABLE lot_production (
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

    produit_uuid UUID NOT NULL,

    recette_uuid UUID,

    date_production DATE NOT NULL,

    heure_production TIME NOT NULL,

    fournee_numero INTEGER NOT NULL,

    type_fournee VARCHAR(30) NOT NULL,

    quantite_produite INTEGER NOT NULL,

    quantite_rebut INTEGER NOT NULL DEFAULT 0,

    employe_uuid UUID NOT NULL,

    cout_farine NUMERIC(12,2),

    CONSTRAINT pk_lot_production
        PRIMARY KEY (id),

    CONSTRAINT uk_lot_production_uuid
        UNIQUE (uuid),

    CONSTRAINT ck_lot_production_fournee_numero
        CHECK (fournee_numero > 0),

    CONSTRAINT ck_lot_production_quantite_produite
        CHECK (quantite_produite >= 0),

    CONSTRAINT ck_lot_production_quantite_rebut
        CHECK (quantite_rebut >= 0),

    CONSTRAINT ck_lot_production_type_fournee
        CHECK (
            type_fournee IN (
                'NUIT',
                'APRES_MIDI',
                'SOIR'
            )
        ),

    CONSTRAINT ck_lot_production_cout_farine
        CHECK (
            cout_farine IS NULL
            OR cout_farine >= 0
        )
);
