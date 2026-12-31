package com.xalispain.onboarding.application.dto;

import java.util.List;

public record OnboardingStockInitialRequest(

//    @NotNull(message = "Le stock initial est obligatoire.")
//    @Valid
//    List<OnboardingStockInitialItemRequest> articles

    List<OnboardingIngredientStockInitialRequest> ingredients,

    List<OnboardingConsommableStockInitialRequest> consommables
) {
}
