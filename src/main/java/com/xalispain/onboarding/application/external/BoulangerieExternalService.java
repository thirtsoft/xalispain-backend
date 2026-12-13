package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface BoulangerieExternalService {

    BoulangerieOnboardingInfo creer(
            String nom,
            String telephone,
            String email,
            String adresse,
            String type
    );

    record BoulangerieOnboardingInfo(
            UUID uuid,
            String code,
            String nom,
            String type
    ) {
    }
}