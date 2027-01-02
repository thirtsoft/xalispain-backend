ALTER TABLE produit
    DROP COLUMN IF EXISTS poids_g,
    DROP COLUMN IF EXISTS unite,
    DROP COLUMN IF EXISTS production_journaliere_estimee,
    DROP COLUMN IF EXISTS gere_stock,
    DROP COLUMN IF EXISTS stock_actuel,
    DROP COLUMN IF EXISTS seuil_alerte;

ALTER TABLE produit
    ADD COLUMN IF NOT EXISTS duree_conservation_jours INTEGER;
