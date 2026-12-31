-- VXX__creer_ref_ingred_cons_boulangerie_et_insert_donnees.sql

SET search_path TO xalispain;

-- ============================================================
-- REFERENTIEL DES INGREDIENTS
-- ============================================================

CREATE TABLE ingredient_referentiel (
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
    nom VARCHAR(100) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_ingredient_referentiel
        PRIMARY KEY (id),

    CONSTRAINT uk_ingredient_referentiel_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_ingredient_referentiel_code
        UNIQUE (code)
);


-- ============================================================
-- REFERENTIEL DES CONSOMMABLES
-- ============================================================

CREATE TABLE consommable_referentiel (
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
    nom VARCHAR(100) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_consommable_referentiel
        PRIMARY KEY (id),

    CONSTRAINT uk_consommable_referentiel_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_consommable_referentiel_code
        UNIQUE (code)
);


-- ============================================================
-- DONNEES DE REFERENCE : INGREDIENTS
-- ============================================================

INSERT INTO ingredient_referentiel (
    id,
    uuid,
    version,
    created_at,
    updated_at,
    created_by,
    updated_by,
    deleted_by,
    deleted_at,
    record_status,
    code,
    nom,
    actif
)
VALUES
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111111',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'FARINE',
    'Farine',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111112',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'LEVURE',
    'Levure',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111113',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'SEL',
    'Sel',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111114',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'EAU',
    'Eau',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111115',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'SUCRE',
    'Sucre',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '11111111-1111-4111-8111-111111111116',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'BEURRE',
    'Beurre',
    TRUE
);


-- ============================================================
-- DONNEES DE REFERENCE : CONSOMMABLES
-- ============================================================

INSERT INTO consommable_referentiel (
    id,
    uuid,
    version,
    created_at,
    updated_at,
    created_by,
    updated_by,
    deleted_by,
    deleted_at,
    record_status,
    code,
    nom,
    actif
)
VALUES
(
    nextval('xalispain_sequence'),
    '22222222-2222-4222-8222-222222222221',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'CHARBON',
    'Charbon',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-4222-8222-222222222222',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'BOIS',
    'Bois',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-4222-8222-222222222223',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'GAZ',
    'Gaz',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-4222-8222-222222222224',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'EMBALLAGE',
    'Emballage',
    TRUE
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-4222-8222-222222222225',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    NULL,
    NULL,
    'ACTIVE',
    'ENTRETIEN',
    'Produit d''entretien',
    TRUE
);



SET search_path TO xalispain;

-- ============================================================
-- 1. INGREDIENT BOULANGERIE
-- ============================================================

CREATE TABLE ingredient_boulangerie (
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

    ingredient_referentiel_uuid UUID NOT NULL,

    unite_stock VARCHAR(20) NOT NULL,
    unite_consommation VARCHAR(20) NOT NULL,

    facteur_conversion NUMERIC(15,3) NOT NULL,

    cout_unitaire_moyen NUMERIC(15,2),

    fournisseur_uuid UUID,

    perissable BOOLEAN NOT NULL DEFAULT FALSE,

    duree_conservation_jours INTEGER,

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_ingredient_boulangerie
        PRIMARY KEY (id),

    CONSTRAINT uk_ingredient_boulangerie_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_ingredient_boulangerie_ingredient
        UNIQUE (
            boulangerie_uuid,
            ingredient_referentiel_uuid
        ),

    CONSTRAINT fk_ingredient_boulangerie_referentiel
        FOREIGN KEY (ingredient_referentiel_uuid)
        REFERENCES ingredient_referentiel (uuid),

    CONSTRAINT ck_ingredient_boulangerie_facteur_conversion
        CHECK (facteur_conversion > 0),

    CONSTRAINT ck_ingredient_boulangerie_duree_conservation
        CHECK (
            duree_conservation_jours IS NULL
            OR duree_conservation_jours > 0
        )
);


-- ============================================================
-- 2. CONSOMMABLE BOULANGERIE
-- ============================================================

CREATE TABLE consommable_boulangerie (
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

    consommable_referentiel_uuid UUID NOT NULL,

    unite_stock VARCHAR(20) NOT NULL,
    unite_consommation VARCHAR(20) NOT NULL,

    facteur_conversion NUMERIC(15,3) NOT NULL,

    cout_unitaire_moyen NUMERIC(15,2),

    fournisseur_uuid UUID,

    necessite_autorisation BOOLEAN NOT NULL DEFAULT FALSE,

    numero_autorisation VARCHAR(80),

    actif BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_consommable_boulangerie
        PRIMARY KEY (id),

    CONSTRAINT uk_consommable_boulangerie_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_consommable_boulangerie_consommable
        UNIQUE (
            boulangerie_uuid,
            consommable_referentiel_uuid
        ),

    CONSTRAINT fk_consommable_boulangerie_referentiel
        FOREIGN KEY (consommable_referentiel_uuid)
        REFERENCES consommable_referentiel (uuid),

    CONSTRAINT ck_consommable_boulangerie_facteur_conversion
        CHECK (facteur_conversion > 0)
);


-- ============================================================
-- 3. STOCK INGREDIENT
-- ============================================================

CREATE TABLE stock_ingredient (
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

    ingredient_boulangerie_uuid UUID NOT NULL,

    quantite_actuelle NUMERIC(15,3) NOT NULL,

    seuil_alerte NUMERIC(15,3) NOT NULL,

    stock_securite NUMERIC(15,3) NOT NULL,

    consommation_journaliere_moyenne NUMERIC(15,3),

    delai_approvisionnement_jours INTEGER,

    CONSTRAINT pk_stock_ingredient
        PRIMARY KEY (id),

    CONSTRAINT uk_stock_ingredient_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_stock_ingredient_boulangerie_ingredient
        UNIQUE (
            boulangerie_uuid,
            ingredient_boulangerie_uuid
        ),

    CONSTRAINT uk_stock_ingredient_ingredient_boulangerie
        UNIQUE (ingredient_boulangerie_uuid),

    CONSTRAINT fk_stock_ingredient_ingredient_boulangerie
        FOREIGN KEY (ingredient_boulangerie_uuid)
        REFERENCES ingredient_boulangerie (uuid),

    CONSTRAINT ck_stock_ingredient_quantite_actuelle
        CHECK (quantite_actuelle >= 0),

    CONSTRAINT ck_stock_ingredient_seuil_alerte
        CHECK (seuil_alerte >= 0),

    CONSTRAINT ck_stock_ingredient_stock_securite
        CHECK (stock_securite >= 0),

    CONSTRAINT ck_stock_ingredient_consommation_moyenne
        CHECK (
            consommation_journaliere_moyenne IS NULL
            OR consommation_journaliere_moyenne >= 0
        ),

    CONSTRAINT ck_stock_ingredient_delai_approvisionnement
        CHECK (
            delai_approvisionnement_jours IS NULL
            OR delai_approvisionnement_jours >= 0
        )
);


-- ============================================================
-- 4. STOCK CONSOMMABLE
-- ============================================================

CREATE TABLE stock_consommable (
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

    consommable_boulangerie_uuid UUID NOT NULL,

    quantite_actuelle NUMERIC(15,3) NOT NULL,

    seuil_alerte NUMERIC(15,3) NOT NULL,

    stock_securite NUMERIC(15,3) NOT NULL,

    consommation_journaliere_moyenne NUMERIC(15,3),

    delai_approvisionnement_jours INTEGER,

    CONSTRAINT pk_stock_consommable
        PRIMARY KEY (id),

    CONSTRAINT uk_stock_consommable_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_stock_consommable_boulangerie_consommable
        UNIQUE (
            boulangerie_uuid,
            consommable_boulangerie_uuid
        ),

    CONSTRAINT uk_stock_consommable_consommable_boulangerie
        UNIQUE (consommable_boulangerie_uuid),

    CONSTRAINT fk_stock_consommable_consommable_boulangerie
        FOREIGN KEY (consommable_boulangerie_uuid)
        REFERENCES consommable_boulangerie (uuid),

    CONSTRAINT ck_stock_consommable_quantite_actuelle
        CHECK (quantite_actuelle >= 0),

    CONSTRAINT ck_stock_consommable_seuil_alerte
        CHECK (seuil_alerte >= 0),

    CONSTRAINT ck_stock_consommable_stock_securite
        CHECK (stock_securite >= 0),

    CONSTRAINT ck_stock_consommable_consommation_moyenne
        CHECK (
            consommation_journaliere_moyenne IS NULL
            OR consommation_journaliere_moyenne >= 0
        ),

    CONSTRAINT ck_stock_consommable_delai_approvisionnement
        CHECK (
            delai_approvisionnement_jours IS NULL
            OR delai_approvisionnement_jours >= 0
        )
);


-- ============================================================
-- 5. MOUVEMENT STOCK INGREDIENT
-- ============================================================

CREATE TABLE mouvement_stock_ingredient (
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

    stock_ingredient_uuid UUID NOT NULL,

    type VARCHAR(30) NOT NULL,

    quantite NUMERIC(15,3) NOT NULL,

    quantite_avant NUMERIC(15,3) NOT NULL,

    quantite_apres NUMERIC(15,3) NOT NULL,

    date_mouvement TIMESTAMP NOT NULL,

    reference_uuid UUID,

    motif VARCHAR(255),

    CONSTRAINT pk_mouvement_stock_ingredient
        PRIMARY KEY (id),

    CONSTRAINT uk_mouvement_stock_ingredient_uuid
        UNIQUE (uuid),

    CONSTRAINT fk_mouvement_stock_ingredient_stock
        FOREIGN KEY (stock_ingredient_uuid)
        REFERENCES stock_ingredient (uuid),

    CONSTRAINT ck_mouvement_stock_ingredient_quantite
        CHECK (quantite > 0),

    CONSTRAINT ck_mouvement_stock_ingredient_quantite_avant
        CHECK (quantite_avant >= 0),

    CONSTRAINT ck_mouvement_stock_ingredient_quantite_apres
        CHECK (quantite_apres >= 0),

    CONSTRAINT ck_mouvement_stock_ingredient_type
        CHECK (
            type IN (
                'STOCK_INITIAL',
                'ACHAT',
                'SORTIE_PRODUCTION',
                'RETOUR',
                'PERTE',
                'AJUSTEMENT_ENTREE',
                'AJUSTEMENT_SORTIE',
                'UTILISATION_INTERNE'
            )
        )
);


-- ============================================================
-- 6. MOUVEMENT STOCK CONSOMMABLE
-- ============================================================

CREATE TABLE mouvement_stock_consommable (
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

    stock_consommable_uuid UUID NOT NULL,

    type VARCHAR(30) NOT NULL,

    quantite NUMERIC(15,3) NOT NULL,

    quantite_avant NUMERIC(15,3) NOT NULL,

    quantite_apres NUMERIC(15,3) NOT NULL,

    date_mouvement TIMESTAMP NOT NULL,

    reference_uuid UUID,

    motif VARCHAR(255),

    CONSTRAINT pk_mouvement_stock_consommable
        PRIMARY KEY (id),

    CONSTRAINT uk_mouvement_stock_consommable_uuid
        UNIQUE (uuid),

    CONSTRAINT fk_mouvement_stock_consommable_stock
        FOREIGN KEY (stock_consommable_uuid)
        REFERENCES stock_consommable (uuid),

    CONSTRAINT ck_mouvement_stock_consommable_quantite
        CHECK (quantite > 0),

    CONSTRAINT ck_mouvement_stock_consommable_quantite_avant
        CHECK (quantite_avant >= 0),

    CONSTRAINT ck_mouvement_stock_consommable_quantite_apres
        CHECK (quantite_apres >= 0),

    CONSTRAINT ck_mouvement_stock_consommable_type
        CHECK (
            type IN (
                'STOCK_INITIAL',
                'ACHAT',
                'SORTIE_PRODUCTION',
                'RETOUR',
                'PERTE',
                'AJUSTEMENT_ENTREE',
                'AJUSTEMENT_SORTIE',
                'UTILISATION_INTERNE'
            )
        )
);
