SET search_path TO xalispain;

-- ============================================================
-- AJOUT DU MODE DE VENTE AUX PARAMETRES DE LA BOULANGERIE
-- ============================================================

ALTER TABLE parametres_boulangerie
    ADD COLUMN mode_vente VARCHAR(20) NOT NULL DEFAULT 'COMPTOIR';

-- ============================================================
-- CONTRAINTE DE VALIDITE DE L'ENUM ModeVente
-- ============================================================

ALTER TABLE parametres_boulangerie
    ADD CONSTRAINT ck_parametres_boulangerie_mode_vente
        CHECK (
            mode_vente IN (
                'COMPTOIR',
                'LIVRAISON',
                'LES_DEUX'
            )
        );

-- ============================================================
-- LE DEFAULT N'EST PLUS NECESSAIRE APRES MIGRATION
-- La valeur doit être fournie explicitement par l'application.
-- ============================================================

ALTER TABLE parametres_boulangerie
    ALTER COLUMN mode_vente DROP DEFAULT;
