INSERT INTO category_produit (
    id,
    uuid,
    version,
    created_at,
    updated_at,
    record_status,
    code,
    libelle,
    description
)
VALUES
(
    nextval('xalispain_sequence'),
    '11111111-1111-1111-1111-111111111111',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'PAIN',
    'Pain',
    'Pains fabriqués et vendus par la boulangerie'
),
(
    nextval('xalispain_sequence'),
    '22222222-2222-2222-2222-222222222222',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'VIENNOISERIE',
    'Viennoiserie',
    'Viennoiseries fabriquées et vendues par la boulangerie'
),
(
    nextval('xalispain_sequence'),
    '33333333-3333-3333-3333-333333333333',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'PATISSERIE',
    'Pâtisserie',
    'Produits de pâtisserie fabriqués et vendus par la boulangerie'
),
(
    nextval('xalispain_sequence'),
    '44444444-4444-4444-4444-444444444444',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'REVENTE',
    'Revente',
    'Produits achetés auprès de fournisseurs et revendus par la boulangerie'
),
(
    nextval('xalispain_sequence'),
    '55555555-5555-5555-5555-555555555555',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'ACTIVE',
    'BOISSON',
    'Boisson',
    'Boissons vendues par la boulangerie'
);
