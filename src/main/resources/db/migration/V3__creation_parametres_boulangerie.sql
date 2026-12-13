CREATE TABLE parametres_boulangerie (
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

    boulangerie_uuid UUID NOT NULL,

    heure_ouverture TIME,
    heure_fermeture TIME,

    heure_debut_solde TIME,
    heure_fin_solde TIME,

    objectif_yield_farine DECIMAL(8, 3),

    seuil_alerte_ecart_caisse DECIMAL(12, 2),

    nb_caisses_physiques INTEGER NOT NULL DEFAULT 1,

    module_livreurs_actif BOOLEAN NOT NULL DEFAULT FALSE,
    module_restaurants_actif BOOLEAN NOT NULL DEFAULT FALSE,
    module_evenementiel_actif BOOLEAN NOT NULL DEFAULT FALSE,
    module_consommables_actif BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT uk_parametres_boulangerie_boulangerie
        UNIQUE (boulangerie_uuid),

    CONSTRAINT ck_parametres_boulangerie_nb_caisses
        CHECK (nb_caisses_physiques >= 1)
);

CREATE INDEX idx_parametres_boulangerie_boulangerie_uuid
    ON parametres_boulangerie (boulangerie_uuid);

ALTER TABLE parametres_boulangerie
        ADD CONSTRAINT fk_parametres_boulangerie_boulangerie
        FOREIGN KEY (boulangerie_uuid)
        REFERENCES boulangerie (uuid);
