package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface BoulangerieExternalService {

    BoulangerieOnboardingInfo creerPourOnboarding(
        UUID utilisateurUuid,
        String nom, String telephone, String adresse, String modeVente
    );

    void modifierPourOnboarding(
        UUID boulangerieUuid,
        String nom, String telephone, String adresse, String modeVente
    );

    record BoulangerieOnboardingInfo(
        UUID uuid,
        String nom,
        String telephone,
        String address
    ) {
    }
}
