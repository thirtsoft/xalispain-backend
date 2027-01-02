package com.xalispain.produit.application.external.dto;


import com.xalispain.shared.model.Unite;

import java.math.BigDecimal;
import java.util.UUID;

public record OnboardingStockInitialIngredientCommand(
    UUID ingredientReferentielUuid,
    BigDecimal quantite,
    Unite uniteStock
) {
}
