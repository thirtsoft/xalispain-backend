-- ============================================================
-- XALISPAIN
-- Reorganisation User Management
-- ============================================================

SET search_path TO xalispain;


-- ============================================================
-- 1. SUPPRESSION DES ANCIENNES TABLES RBAC
-- ============================================================

DROP TABLE IF EXISTS role_permission CASCADE;
DROP TABLE IF EXISTS permission CASCADE;
DROP TABLE IF EXISTS role CASCADE;


-- ============================================================
-- 2. ROLE_BOULANGERIE
-- ============================================================

ALTER TABLE role_boulangerie
    DROP CONSTRAINT IF EXISTS uk_role_boulangerie_code;

ALTER TABLE role_boulangerie
    ADD CONSTRAINT uk_role_boulangerie_code
    UNIQUE (boulangerie_uuid, code);


-- ============================================================
-- 3. MEMBRE_BOULANGERIE
-- ============================================================

ALTER TABLE membre_boulangerie
    DROP CONSTRAINT IF EXISTS uk_membre_boulangerie_utilisateur;

ALTER TABLE membre_boulangerie
    ADD CONSTRAINT uk_membre_boulangerie_utilisateur
    UNIQUE (boulangerie_uuid, utilisateur_uuid);


-- ------------------------------------------------------------
-- Dates d'appartenance
-- ------------------------------------------------------------

ALTER TABLE membre_boulangerie
    ADD COLUMN IF NOT EXISTS date_debut DATE NOT NULL;

ALTER TABLE membre_boulangerie
    ADD COLUMN IF NOT EXISTS date_fin DATE;


-- ------------------------------------------------------------
-- Cohérence des dates
-- ------------------------------------------------------------

ALTER TABLE membre_boulangerie
    DROP CONSTRAINT IF EXISTS ck_membre_boulangerie_dates;

ALTER TABLE membre_boulangerie
    ADD CONSTRAINT ck_membre_boulangerie_dates
    CHECK (
        date_fin IS NULL
        OR date_debut IS NULL
        OR date_fin >= date_debut
    );


-- ============================================================
-- 4. ROLE_ACTION
-- ============================================================

ALTER TABLE role_action
    DROP CONSTRAINT IF EXISTS uk_role_action;

ALTER TABLE role_action
    DROP CONSTRAINT IF EXISTS ck_role_action_un_seul_role;

ALTER TABLE role_action
    ADD CONSTRAINT ck_role_action_un_seul_role
    CHECK (
        (role_boulangerie_uuid IS NOT NULL AND role_saas_uuid IS NULL)
        OR
        (role_boulangerie_uuid IS NULL AND role_saas_uuid IS NOT NULL)
    );


-- ------------------------------------------------------------
-- Unicité RoleBoulangerie / Action
-- ------------------------------------------------------------

DROP INDEX IF EXISTS uk_role_boulangerie_action;

CREATE UNIQUE INDEX uk_role_boulangerie_action
    ON role_action (role_boulangerie_uuid, action_uuid)
    WHERE role_boulangerie_uuid IS NOT NULL;


-- ------------------------------------------------------------
-- Unicité RoleSaas / Action
-- ------------------------------------------------------------

DROP INDEX IF EXISTS uk_role_saas_action;

CREATE UNIQUE INDEX uk_role_saas_action
    ON role_action (role_saas_uuid, action_uuid)
    WHERE role_saas_uuid IS NOT NULL;


-- ============================================================
-- 5. INVITATION UTILISATEUR
-- ============================================================

-- L'ancien nom était invitation_boulangerie.
-- La table est désormais globale.

DO $$
BEGIN
    IF to_regclass('xalispain.invitation_boulangerie') IS NOT NULL
       AND to_regclass('xalispain.invitation_utilisateur') IS NULL THEN

        ALTER TABLE invitation_boulangerie
            RENAME TO invitation_utilisateur;

    END IF;
END
$$;


-- ============================================================
-- 5.1 Colonnes rôles
-- ============================================================

ALTER TABLE invitation_utilisateur
    ADD COLUMN IF NOT EXISTS role_boulangerie_uuid UUID;

ALTER TABLE invitation_utilisateur
    ADD COLUMN IF NOT EXISTS role_saas_uuid UUID;


-- ============================================================
-- 5.2 Token
-- ============================================================

ALTER TABLE invitation_utilisateur
    ADD COLUMN IF NOT EXISTS token_hash VARCHAR(128);


-- ============================================================
-- 5.3 Suppression des anciennes colonnes
-- ============================================================

ALTER TABLE invitation_utilisateur
    DROP COLUMN IF EXISTS role_uuid;

ALTER TABLE invitation_utilisateur
    DROP COLUMN IF EXISTS token;


-- ============================================================
-- 5.4 Boulangerie optionnelle
-- ============================================================

ALTER TABLE invitation_utilisateur
    ALTER COLUMN boulangerie_uuid DROP NOT NULL;


-- ============================================================
-- 5.5 Token obligatoire
-- ============================================================

ALTER TABLE invitation_utilisateur
    ALTER COLUMN token_hash SET NOT NULL;


-- ============================================================
-- 5.6 Unicité du token hash
-- ============================================================

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS invitation_boulangerie_token_key;

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS invitation_utilisateur_token_hash_key;

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS uk_invitation_token_hash;

ALTER TABLE invitation_utilisateur
    ADD CONSTRAINT uk_invitation_token_hash
    UNIQUE (token_hash);


-- ============================================================
-- 5.7 Contact obligatoire
-- ============================================================

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS ck_invitation_contact;

ALTER TABLE invitation_utilisateur
    ADD CONSTRAINT ck_invitation_contact
    CHECK (
        email IS NOT NULL
        OR mobile IS NOT NULL
    );


-- ============================================================
-- 5.8 Exactement un type de rôle
-- ============================================================

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS ck_invitation_role;

ALTER TABLE invitation_utilisateur
    ADD CONSTRAINT ck_invitation_role
    CHECK (
        (role_boulangerie_uuid IS NOT NULL AND role_saas_uuid IS NULL)
        OR
        (role_boulangerie_uuid IS NULL AND role_saas_uuid IS NOT NULL)
    );


-- ============================================================
-- 5.9 Cohérence invitation / boulangerie
-- ============================================================

ALTER TABLE invitation_utilisateur
    DROP CONSTRAINT IF EXISTS ck_invitation_contexte_boulangerie;

ALTER TABLE invitation_utilisateur
    ADD CONSTRAINT ck_invitation_contexte_boulangerie
    CHECK (
        (
            role_boulangerie_uuid IS NOT NULL
            AND boulangerie_uuid IS NOT NULL
        )
        OR
        (
            role_saas_uuid IS NOT NULL
            AND boulangerie_uuid IS NULL
        )
    );


-- ============================================================
-- 6. INDEX
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_role_action_action
    ON role_action (action_uuid);

CREATE INDEX IF NOT EXISTS idx_membre_boulangerie_utilisateur
    ON membre_boulangerie (utilisateur_uuid);

CREATE INDEX IF NOT EXISTS idx_invitation_utilisateur_email
    ON invitation_utilisateur (email);

CREATE INDEX IF NOT EXISTS idx_invitation_utilisateur_mobile
    ON invitation_utilisateur (mobile);

CREATE INDEX IF NOT EXISTS idx_invitation_utilisateur_statut
    ON invitation_utilisateur (statut);


-- ============================================================
-- FIN
-- ============================================================
