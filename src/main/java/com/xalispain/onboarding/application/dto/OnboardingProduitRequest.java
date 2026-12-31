package com.xalispain.onboarding.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OnboardingProduitRequest(

    @NotBlank(message = "L'identifiant du produit est obligatoire.")
    String code,

    @NotBlank(message = "Le nom du produit est obligatoire.")
    @Size(max = 150, message = "Le nom du produit ne peut pas dépasser 150 caractères.")
    String nom,

    @NotNull(message = "Le prix du produit est obligatoire.")
    @Min(value = 0, message = "Le prix ne peut pas être négatif.")
    Integer prix,

    @NotBlank(message = "L'unité du produit est obligatoire.")
    @Size(max = 30, message = "L'unité ne peut pas dépasser 30 caractères.")
    String unite,

    @NotBlank(message = "La catégorie du produit est obligatoire.")
    String categorieProduitCode,

    @NotNull(message = "La production journalière est obligatoire.")
    @Min(value = 0, message = "La production journalière ne peut pas être négative.")
    Integer productionJournaliereEstimee
) {
}
