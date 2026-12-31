package com.xalispain.onboarding.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OnboardingBoulangerieRequest(

    @NotBlank(message = "Le nom de la boulangerie est obligatoire.")
    @Size(max = 150, message = "Le nom de la boulangerie ne peut pas dépasser 150 caractères.")
    String nom,

    @NotBlank(message = "Le téléphone est obligatoire.")
    @Size(max = 30, message = "Le téléphone ne peut pas dépasser 30 caractères.")
    String telephone,

    @Size(max = 255, message = "L'adresse ne peut pas dépasser 255 caractères.")
    String adresse,

    @NotBlank(message = "Le mode de vente est obligatoire.")
    String modeVente
) {
}
