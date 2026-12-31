package com.xalispain.onboarding.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OnboardingProduitsCaisseRequest(

    @NotEmpty(message = "Sélectionnez au moins un produit.")
    @Valid
    List<OnboardingProduitRequest> produits,

    @NotEmpty(message = "Sélectionnez au moins un moyen de paiement.")
    @Valid
    List<OnboardingMoyenPaiementRequest> moyensPaiement
) {
}
