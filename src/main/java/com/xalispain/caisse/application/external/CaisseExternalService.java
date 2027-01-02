package com.xalispain.caisse.application.external;

import java.util.List;
import java.util.UUID;

public interface CaisseExternalService {

    void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
    );

}
