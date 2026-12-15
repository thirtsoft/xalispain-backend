-- ================================================================
-- V11 - REFONTE USER MANAGEMENT
-- ================================================================

-- ================================================================
-- 1. ROLE BOULANGERIE
-- ================================================================

CREATE TABLE role_boulangerie
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,
    boulangerie_uuid  UUID         NOT NULL,
    code              VARCHAR(50)  NOT NULL,
    libelle           VARCHAR(100) NOT NULL,
    systeme           BOOLEAN      NOT NULL DEFAULT FALSE,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_role_boulangerie PRIMARY KEY (id),
    CONSTRAINT uk_role_boulangerie_uuid UNIQUE (uuid),
    CONSTRAINT uk_role_boulangerie_code
        UNIQUE (boulangerie_uuid, code),

    CONSTRAINT ck_role_boulangerie_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_role_boulangerie_boulangerie_uuid
    ON role_boulangerie (boulangerie_uuid);

CREATE INDEX idx_role_boulangerie_code
    ON role_boulangerie (code);


-- ================================================================
-- 2. ROLE SAAS
-- ================================================================

CREATE TABLE role_saas
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,
    code              VARCHAR(50)  NOT NULL,
    libelle            VARCHAR(100) NOT NULL,
    systeme            BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_role_saas PRIMARY KEY (id),
    CONSTRAINT uk_role_saas_uuid UNIQUE (uuid),
    CONSTRAINT uk_role_saas_code UNIQUE (code),

    CONSTRAINT ck_role_saas_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_role_saas_code
    ON role_saas (code);


-- ================================================================
-- 3. ACTION
-- ================================================================

CREATE TABLE action
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,
    code              VARCHAR(80)  NOT NULL,
    libelle           VARCHAR(120) NOT NULL,
    module            VARCHAR(50)  NOT NULL,
    contexte          VARCHAR(20)  NOT NULL,
    active            BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_action PRIMARY KEY (id),
    CONSTRAINT uk_action_uuid UNIQUE (uuid),
    CONSTRAINT uk_action_code UNIQUE (code),

    CONSTRAINT ck_action_contexte
        CHECK (
            contexte IN (
                'BOULANGERIE',
                'SAAS'
            )
        ),

    CONSTRAINT ck_action_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_action_contexte_active
    ON action (contexte, active);

CREATE INDEX idx_action_module
    ON action (module);


-- ================================================================
-- 4. MEMBRE BOULANGERIE
-- ================================================================

CREATE TABLE membre_boulangerie
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,

    utilisateur_uuid  UUID         NOT NULL,
    boulangerie_uuid  UUID         NOT NULL,
    role_uuid         UUID         NOT NULL,

    statut            VARCHAR(20)  NOT NULL,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_membre_boulangerie PRIMARY KEY (id),
    CONSTRAINT uk_membre_boulangerie_uuid UNIQUE (uuid),

    CONSTRAINT uk_membre_boulangerie_utilisateur_boulangerie
        UNIQUE (utilisateur_uuid, boulangerie_uuid),

    CONSTRAINT fk_membre_boulangerie_role
        FOREIGN KEY (role_uuid)
        REFERENCES role_boulangerie (uuid),

    CONSTRAINT ck_membre_boulangerie_statut
        CHECK (
            statut IN (
                'ACTIF',
                'INVITE',
                'SUSPENDU',
                'DESACTIVE'
            )
        ),

    CONSTRAINT ck_membre_boulangerie_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_membre_boulangerie_utilisateur_uuid
    ON membre_boulangerie (utilisateur_uuid);

CREATE INDEX idx_membre_boulangerie_boulangerie_uuid
    ON membre_boulangerie (boulangerie_uuid);

CREATE INDEX idx_membre_boulangerie_role_uuid
    ON membre_boulangerie (role_uuid);

CREATE INDEX idx_membre_boulangerie_boulangerie_statut
    ON membre_boulangerie (boulangerie_uuid, statut);


-- ================================================================
-- 5. ROLE ACTION
-- ================================================================
-- Un RoleAction associe une action à un rôle.
-- Le rôle peut être :
--   - un RoleBoulangerie
--   - un RoleSaas
--
-- role_type permet de distinguer les deux.
-- La FK polymorphe n'est volontairement pas créée :
-- PostgreSQL ne permet pas qu'une même colonne référence
-- deux tables différentes.
-- La cohérence role_type / role_uuid est donc gérée par le domaine.

CREATE TABLE role_action
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,

    role_uuid         UUID         NOT NULL,
    role_type         VARCHAR(20)  NOT NULL,
    action_uuid       UUID         NOT NULL,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_role_action PRIMARY KEY (id),
    CONSTRAINT uk_role_action_uuid UNIQUE (uuid),

    CONSTRAINT uk_role_action_role_action
        UNIQUE (role_uuid, role_type, action_uuid),

    CONSTRAINT fk_role_action_action
        FOREIGN KEY (action_uuid)
        REFERENCES action (uuid),

    CONSTRAINT ck_role_action_role_type
        CHECK (
            role_type IN (
                'BOULANGERIE',
                'SAAS'
            )
        ),

    CONSTRAINT ck_role_action_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_role_action_role
    ON role_action (role_uuid, role_type);

CREATE INDEX idx_role_action_action_uuid
    ON role_action (action_uuid);


-- ================================================================
-- 6. MEMBRE SAAS
-- ================================================================

CREATE TABLE membre_saas
(
    id                BIGINT       NOT NULL,
    uuid              UUID         NOT NULL,

    utilisateur_uuid  UUID         NOT NULL,
    role_uuid         UUID         NOT NULL,
    actif             BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_membre_saas PRIMARY KEY (id),
    CONSTRAINT uk_membre_saas_uuid UNIQUE (uuid),
    CONSTRAINT uk_membre_saas_utilisateur UNIQUE (utilisateur_uuid),

    CONSTRAINT fk_membre_saas_role
        FOREIGN KEY (role_uuid)
        REFERENCES role_saas (uuid),

    CONSTRAINT ck_membre_saas_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_membre_saas_role_uuid
    ON membre_saas (role_uuid);

CREATE INDEX idx_membre_saas_actif
    ON membre_saas (actif);


-- ================================================================
-- 7. INVITATION BOULANGERIE
-- ================================================================

CREATE TABLE invitation_boulangerie
(
    id                BIGINT        NOT NULL,
    uuid              UUID          NOT NULL,

    boulangerie_uuid  UUID          NOT NULL,
    email             VARCHAR(150),
    mobile            VARCHAR(30),
    role_uuid         UUID          NOT NULL,
    token             VARCHAR(120)  NOT NULL,
    statut            VARCHAR(20)   NOT NULL,
    expire_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    acceptee_at       TIMESTAMP WITH TIME ZONE,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_by        UUID,
    updated_by        UUID,
    deleted_by        UUID,
    deleted_at        TIMESTAMP WITH TIME ZONE,
    record_status     VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    version           BIGINT        NOT NULL DEFAULT 0,

    CONSTRAINT pk_invitation_boulangerie PRIMARY KEY (id),
    CONSTRAINT uk_invitation_boulangerie_uuid UNIQUE (uuid),
    CONSTRAINT uk_invitation_boulangerie_token UNIQUE (token),

    CONSTRAINT fk_invitation_boulangerie_role
        FOREIGN KEY (role_uuid)
        REFERENCES role_boulangerie (uuid),

    CONSTRAINT ck_invitation_boulangerie_statut
        CHECK (
            statut IN (
                'EN_ATTENTE',
                'ACCEPTEE',
                'EXPIREE',
                'ANNULEE'
            )
        ),

    CONSTRAINT ck_invitation_boulangerie_contact
        CHECK (
            email IS NOT NULL
            OR mobile IS NOT NULL
        ),

    CONSTRAINT ck_invitation_boulangerie_record_status
        CHECK (
            record_status IN (
                'ACTIVE',
                'INACTIVE',
                'ARCHIVED',
                'DELETED'
            )
        )
);

CREATE INDEX idx_invitation_boulangerie_boulangerie_uuid
    ON invitation_boulangerie (boulangerie_uuid);

CREATE INDEX idx_invitation_boulangerie_role_uuid
    ON invitation_boulangerie (role_uuid);

CREATE INDEX idx_invitation_boulangerie_statut
    ON invitation_boulangerie (statut);

CREATE INDEX idx_invitation_boulangerie_expire_at
    ON invitation_boulangerie (expire_at);


-- ================================================================
-- 8. MIGRATION DES UTILISATEURS EXISTANTS
-- ================================================================

-- ================================================================
-- 8.1 Création des rôles boulangerie à partir des anciens rôles
-- ================================================================

INSERT INTO role_boulangerie
(
    id,
    uuid,
    boulangerie_uuid,
    code,
    libelle,
    systeme,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    u.boulangerie_uuid,
    r.code,
    r.libelle,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role r
CROSS JOIN (
    SELECT DISTINCT boulangerie_uuid
    FROM utilisateur
    WHERE boulangerie_uuid IS NOT NULL
) u
WHERE r.code IN (
    'GERANT',
    'BOULANGER',
    'CAISSIER',
    'COMPTABLE',
    'MANAGER'
);


-- ================================================================
-- 8.2 Création des membres boulangerie
-- ================================================================

INSERT INTO membre_boulangerie
(
    id,
    uuid,
    utilisateur_uuid,
    boulangerie_uuid,
    role_uuid,
    statut,
    created_at,
    updated_at,
    created_by,
    updated_by,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    u.uuid,
    u.boulangerie_uuid,
    rb.uuid,
    'ACTIF',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    u.created_by,
    u.updated_by,
    u.record_status,
    u.version
FROM utilisateur u
JOIN role r
    ON r.id = u.role_id
JOIN role_boulangerie rb
    ON rb.boulangerie_uuid = u.boulangerie_uuid
   AND rb.code = r.code
WHERE u.boulangerie_uuid IS NOT NULL;


-- ================================================================
-- 8.3 Création des rôles SaaS
-- ================================================================

INSERT INTO role_saas
(
    id,
    uuid,
    code,
    libelle,
    systeme,
    created_at,
    updated_at,
    record_status,
    version
)
VALUES
(
    nextval('xalispain_sequence'),
    '33333333-3333-3333-3333-000000000001',
    'SUPER_ADMIN_SAAS',
    'Super administrateur SaaS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '33333333-3333-3333-3333-000000000002',
    'ADMIN_SAAS',
    'Administrateur SaaS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '33333333-3333-3333-3333-000000000003',
    'SUPPORT_SAAS',
    'Support SaaS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
);


-- ================================================================
-- 8.4 Migration des membres SaaS existants
-- ================================================================

INSERT INTO membre_saas
(
    id,
    uuid,
    utilisateur_uuid,
    role_uuid,
    actif,
    created_at,
    updated_at,
    created_by,
    updated_by,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    u.uuid,
    rs.uuid,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    u.created_by,
    u.updated_by,
    u.record_status,
    u.version
FROM utilisateur u
JOIN role_saas rs
    ON rs.code = CASE
        WHEN u.role_id IS NOT NULL THEN (
            SELECT r.code
            FROM role r
            WHERE r.id = u.role_id
        )
        ELSE NULL
    END
WHERE rs.code IN (
    'SUPER_ADMIN_SAAS',
    'ADMIN_SAAS',
    'SUPPORT_SAAS'
);


-- ================================================================
-- 9. ACTIONS DE BASE XALISPAIN
-- ================================================================

INSERT INTO action
(
    id,
    uuid,
    code,
    libelle,
    module,
    contexte,
    active,
    created_at,
    updated_at,
    record_status,
    version
)
VALUES
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000001',
    'VENTE_CREER',
    'Créer une vente',
    'VENTE',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000002',
    'VENTE_ANNULER',
    'Annuler une vente',
    'VENTE',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000003',
    'STOCK_CONSULTER',
    'Consulter le stock',
    'STOCK',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000004',
    'STOCK_AJUSTER',
    'Ajuster le stock',
    'STOCK',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000005',
    'CAISSE_OUVRIR',
    'Ouvrir une caisse',
    'CAISSE',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000006',
    'CAISSE_CLOTURER',
    'Clôturer une caisse',
    'CAISSE',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000007',
    'PRODUIT_MODIFIER',
    'Modifier un produit',
    'PRODUIT',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000008',
    'UTILISATEUR_INVITER',
    'Inviter un utilisateur',
    'UTILISATEUR',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000009',
    'RAPPORT_CONSULTER',
    'Consulter les rapports',
    'REPORTING',
    'BOULANGERIE',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
);


-- ================================================================
-- 10. ACTIONS SAAS MANAGEMENT
-- ================================================================
-- Préparées dès maintenant pour permettre à RoleSaas
-- d'utiliser exactement le même mécanisme RoleAction.

INSERT INTO action
(
    id,
    uuid,
    code,
    libelle,
    module,
    contexte,
    active,
    created_at,
    updated_at,
    record_status,
    version
)
VALUES
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000101',
    'BOULANGERIE_CONSULTER',
    'Consulter une boulangerie',
    'SAAS_MANAGEMENT',
    'SAAS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000102',
    'UTILISATEUR_CONSULTER',
    'Consulter un utilisateur',
    'SAAS_MANAGEMENT',
    'SAAS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-000000000103',
    'ABONNEMENT_CONSULTER',
    'Consulter les abonnements',
    'SAAS_MANAGEMENT',
    'SAAS',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
);


-- ================================================================
-- 11. ATTRIBUTION DES ACTIONS AUX RÔLES BOULANGERIE
-- ================================================================

INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rb.uuid,
    'BOULANGERIE',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_boulangerie rb
CROSS JOIN action a
WHERE rb.code = 'GERANT'
  AND a.contexte = 'BOULANGERIE';


INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rb.uuid,
    'BOULANGERIE',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_boulangerie rb
JOIN action a
    ON a.code IN (
        'VENTE_CREER',
        'STOCK_CONSULTER',
        'CAISSE_OUVRIR'
    )
WHERE rb.code = 'CAISSIER';


INSERT INTO role_action
(
    id,
    uuid,
    role_type,
    role_uuid,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    'BOULANGERIE',
    rb.uuid,
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_boulangerie rb
JOIN action a
    ON a.code = 'STOCK_CONSULTER'
WHERE rb.code = 'BOULANGER';


INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rb.uuid,
    'BOULANGERIE',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_boulangerie rb
JOIN action a
    ON a.code IN (
        'RAPPORT_CONSULTER',
        'STOCK_CONSULTER'
    )
WHERE rb.code = 'COMPTABLE';


INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rb.uuid,
    'BOULANGERIE',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_boulangerie rb
CROSS JOIN action a
WHERE rb.code = 'MANAGER'
  AND a.contexte = 'BOULANGERIE';


-- ================================================================
-- 12. ATTRIBUTION DES ACTIONS AUX RÔLES SAAS
-- ================================================================

INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rs.uuid,
    'SAAS',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_saas rs
CROSS JOIN action a
WHERE rs.code = 'SUPER_ADMIN_SAAS'
  AND a.contexte = 'SAAS';


INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rs.uuid,
    'SAAS',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_saas rs
CROSS JOIN action a
WHERE rs.code = 'ADMIN_SAAS'
  AND a.contexte = 'SAAS';


INSERT INTO role_action
(
    id,
    uuid,
    role_uuid,
    role_type,
    action_uuid,
    created_at,
    updated_at,
    record_status,
    version
)
SELECT
    nextval('xalispain_sequence'),
    gen_random_uuid(),
    rs.uuid,
    'SAAS',
    a.uuid,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    0
FROM role_saas rs
JOIN action a
    ON a.code IN (
        'BOULANGERIE_CONSULTER',
        'UTILISATEUR_CONSULTER'
    )
WHERE rs.code = 'SUPPORT_SAAS';


-- ================================================================
-- 13. SUPPRESSION DE L'ANCIEN MODÈLE
-- ================================================================

ALTER TABLE utilisateur
    DROP CONSTRAINT IF EXISTS fk_utilisateur_role;

DROP INDEX IF EXISTS idx_utilisateur_boulangerie_uuid;
DROP INDEX IF EXISTS idx_utilisateur_role_id;

ALTER TABLE utilisateur
    DROP COLUMN IF EXISTS boulangerie_uuid;

ALTER TABLE utilisateur
    DROP COLUMN IF EXISTS role_id;


-- ================================================================
-- 14. INDEX UTILISATEUR
-- ================================================================

CREATE INDEX idx_utilisateur_nom_prenom
    ON utilisateur (nom, prenom);


-- ================================================================
-- FIN V11
-- ================================================================
