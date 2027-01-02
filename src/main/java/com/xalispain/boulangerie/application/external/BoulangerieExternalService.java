package com.xalispain.boulangerie.application.external;

import com.xalispain.boulangerie.application.external.dto.BoulangerieOnboardingInfo;

import java.util.UUID;


public interface BoulangerieExternalService {

    BoulangerieOnboardingInfo creerPourOnboarding(
        UUID utilisateurUuid,
        String nom, String telephone,
        String adresse, String modeVente
    );

    void modifierPourOnboarding(
        UUID boulangerieUuid, String nom, String telephone,
        String adresse, String modeVente
    );
}
