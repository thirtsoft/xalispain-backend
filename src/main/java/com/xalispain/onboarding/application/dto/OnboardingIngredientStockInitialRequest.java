package com.xalispain.onboarding.application.dto;

import com.xalispain.shared.model.Unite;

import java.math.BigDecimal;
import java.util.UUID;

public record OnboardingIngredientStockInitialRequest(
    UUID ingredientReferentielUuid,
    BigDecimal quantite,
    Unite uniteStock
) {}
