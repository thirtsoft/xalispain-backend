package com.xalispain.produit.application.dto;

import com.xalispain.shared.model.Unite;

import java.math.BigDecimal;
import java.util.UUID;

public record StockInitialIngredientCommand(
    UUID ingredientReferentielUuid,
    BigDecimal quantite,
    Unite uniteStock
) {}
