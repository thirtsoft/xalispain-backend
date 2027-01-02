package com.xalispain.produit.application.external;

import com.xalispain.produit.application.external.dto.OnboardingStockInitialIngredientCommand;

import java.util.List;
import java.util.UUID;

public interface StockProduitExternalService {

    void initialiserStockDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingStockInitialIngredientCommand> ingredients
    );
}
