package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface RoleBoulangerExternalService {

    RoleBoulangerOnboardingInfo creerRoleProprietaire(
        UUID boulangerieUuid
    );

    record RoleBoulangerOnboardingInfo(
        UUID uuid,
        String code,
        String libelle
    ) {
    }
}
