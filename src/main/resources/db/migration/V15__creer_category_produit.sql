SET search_path TO xalispain;

-- ============================================================
-- CATEGORIES DES PRODUITS
-- ============================================================

CREATE TABLE category_produit (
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

    CONSTRAINT pk_category_produit
        PRIMARY KEY (id),

    CONSTRAINT uk_category_produit_uuid
        UNIQUE (uuid),

    CONSTRAINT uk_category_produit_code
        UNIQUE (code)
);
