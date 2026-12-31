package com.xalispain.onboarding.application.dto;

import jakarta.validation.constraints.NotBlank;

public record OnboardingMoyenPaiementRequest(

    @NotBlank(message = "Le moyen de paiement est obligatoire.")
    String code
) {
}
