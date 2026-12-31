package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface RoleExternalService {

    RoleOnboardingInfo creerRoleProprietaire(
        UUID boulangerieUuid
    );

    record RoleOnboardingInfo(
        UUID uuid,
        String code,
        String libelle
    ) {
    }
}
