-- ============================================================
-- xalispain
-- Phase 1
-- Shared persistence + Boulangerie
-- ============================================================

-- ------------------------------------------------------------
-- Sequence commune aux identifiants internes
-- ------------------------------------------------------------

CREATE SEQUENCE xalispain_sequence
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 50;


-- ------------------------------------------------------------
-- Table boulangerie
-- ------------------------------------------------------------
CREATE TABLE boulangerie (
    id BIGSERIAL PRIMARY KEY,
    uuid UUID NOT NULL UNIQUE,

    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    deleted_at       TIMESTAMP WITH TIME ZONE,
    record_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version          BIGINT NOT NULL DEFAULT 0,

    nom VARCHAR(150) NOT NULL,
    raison_sociale VARCHAR(150),
    numero_identification_fiscal VARCHAR(30),
    registre_commerce VARCHAR(50),
    telephone VARCHAR(30),
    email VARCHAR(120),
    adresse VARCHAR(250),
    ville VARCHAR(50),

    pays_uuid UUID NOT NULL,
    region_uuid UUID,
    devise_uuid UUID NOT NULL,

    tva_taux DECIMAL(5, 2)
);

CREATE INDEX idx_boulangerie_nom ON boulangerie (nom);
CREATE INDEX idx_boulangerie_raison_sociale ON boulangerie (raison_sociale);
CREATE INDEX idx_boulangerie_region_uuid ON boulangerie (region_uuid);
CREATE INDEX idx_boulangerie_pays_uuid ON boulangerie (pays_uuid);
CREATE INDEX idx_boulangerie_devise_uuid ON boulangerie (devise_uuid);
