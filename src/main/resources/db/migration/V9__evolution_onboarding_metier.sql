ALTER TABLE onboarding
    ADD COLUMN role_uuid UUID;

ALTER TABLE onboarding
    ADD COLUMN nom_boulangerie VARCHAR(150);

ALTER TABLE onboarding
    ADD COLUMN telephone_boulangerie VARCHAR(30);

ALTER TABLE onboarding
    ADD COLUMN email_boulangerie VARCHAR(180);

ALTER TABLE onboarding
    ADD COLUMN adresse_boulangerie VARCHAR(255);

ALTER TABLE onboarding
    ADD COLUMN plan_uuid UUID;

CREATE INDEX idx_onboarding_role_uuid
    ON onboarding (role_uuid);

CREATE INDEX idx_onboarding_plan_uuid
    ON onboarding (plan_uuid);