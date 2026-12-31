SET search_path TO xalispain;

-- ============================================================
-- PRODUITS
-- ============================================================

CREATE TABLE produit (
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

    categorie_produit_uuid UUID NOT NULL,

    prix_vente NUMERIC(10,2) NOT NULL,

    poids_g INTEGER,

    unite VARCHAR(30) NOT NULL,

    production_journaliere_estimee INTEGER,

    est_revendu BOOLEAN NOT NULL DEFAULT FALSE,

    cout_achat NUMERIC(10,2),

    gere_stock BOOLEAN NOT NULL DEFAULT FALSE,

    stock_actuel NUMERIC(12,3) NOT NULL,

    seuil_alerte NUMERIC(12,3),

    duree_conservation_jours INTEGER,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_produit
        PRIMARY KEY (id),

    CONSTRAINT uk_produit_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_produit_boulangerie_code
        UNIQUE (
            boulangerie_uuid,
            code
        ),

    CONSTRAINT ck_produit_prix_vente
        CHECK (prix_vente >= 0),

    CONSTRAINT ck_produit_poids_g
        CHECK (
            poids_g IS NULL
            OR poids_g > 0
        ),

    CONSTRAINT ck_produit_production_journaliere_estimee
        CHECK (
            production_journaliere_estimee IS NULL
            OR production_journaliere_estimee >= 0
        ),

    CONSTRAINT ck_produit_cout_achat
        CHECK (
            cout_achat IS NULL
            OR cout_achat >= 0
        ),

    CONSTRAINT ck_produit_stock_actuel
        CHECK (stock_actuel >= 0),

    CONSTRAINT ck_produit_seuil_alerte
        CHECK (
            seuil_alerte IS NULL
            OR seuil_alerte >= 0
        ),

    CONSTRAINT ck_produit_duree_conservation
        CHECK (
            duree_conservation_jours IS NULL
            OR duree_conservation_jours > 0
        )
);
