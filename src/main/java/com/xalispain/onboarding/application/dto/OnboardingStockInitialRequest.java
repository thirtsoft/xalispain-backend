package com.xalispain.onboarding.application.dto;

import java.util.List;

public record OnboardingStockInitialRequest(

    List<OnboardingIngredientStockInitialRequest> ingredients
) {
}
