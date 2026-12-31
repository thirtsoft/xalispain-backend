package com.xalispain.caisse.application.external;

import java.util.List;
import java.util.UUID;

public interface CaisseRestService {

    void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
    );

}
