package com.xalispain.onboarding.application.dto;

import java.util.List;
import java.util.UUID;

public record OnboardingRecapitulatifResponse(

    UUID roleUuid,
    String roleCode,
    String roleLibelle,

    String nomBoulangerie,
    String telephone,
    String email,
    String adresse,

    List<OnboardingRecapitulatifFonctionnaliteResponse> fonctionnalites

) {
    public OnboardingRecapitulatifResponse {
        fonctionnalites = fonctionnalites == null
            ? List.of() : List.copyOf(fonctionnalites);
    }
}
