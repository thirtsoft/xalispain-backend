package com.xalispain.onboarding.application.external;

import com.xalispain.onboarding.application.dto.OnboardingMoyenPaiementRequest;

import java.util.List;
import java.util.UUID;

public interface ReferentielExternalService {

    void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementRequest> moyensPaiement,
        Integer productionJournaliereEstimee
    );

}
