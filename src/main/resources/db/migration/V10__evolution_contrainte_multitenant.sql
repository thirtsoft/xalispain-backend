CREATE UNIQUE INDEX uk_abonnement_boulangerie_plan
    ON abonnement (boulangerie_uuid, plan_abonnement_id);

CREATE UNIQUE INDEX uk_abonnement_boulangerie_encours
    ON abonnement (boulangerie_uuid)
    WHERE statut_abonnement IN (
        'EN_PERIODE_ESSAI',
        'ACTIF',
        'SUSPENDU'
    );

ALTER TABLE role
    ADD COLUMN type_role VARCHAR(30);

UPDATE role
SET type_role = 'BOULANGERIE'
WHERE code IN (
               'GERANT',
               'COMPTABLE',
               'CAISSIER',
               'BOULANGER'
    );

UPDATE role
SET type_role = 'GERANT'
WHERE code = 'GERANT';