package com.xalispain.onboarding.application.external;

import java.time.LocalDate;
import java.util.UUID;

public interface AbonnementExternalService {

    AbonnementOnboardingInfo creerEssai(UUID boulangerieUuid, UUID planUuid, LocalDate dateDebut);

    record AbonnementOnboardingInfo(
            UUID uuid,
            UUID boulangerieUuid,
            UUID planUuid,
            LocalDate dateDebut,
            LocalDate dateFin,
            String statut
    ) {
    }
}