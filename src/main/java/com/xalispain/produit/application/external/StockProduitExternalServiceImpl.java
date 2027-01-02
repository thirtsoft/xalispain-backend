package com.xalispain.produit.application.external;


import com.xalispain.produit.application.dto.StockInitialIngredientCommand;
import com.xalispain.produit.application.external.dto.OnboardingStockInitialIngredientCommand;
import com.xalispain.produit.application.service.IngredientStockService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class StockProduitExternalServiceImpl implements StockProduitExternalService {

    private final IngredientStockService ingredientStockService;

    public StockProduitExternalServiceImpl(
        IngredientStockService ingredientStockService
    ) {
        this.ingredientStockService = ingredientStockService;
    }

    @Override
    @Transactional
    public void initialiserStockDepuisOnboarding(UUID boulangerieUuid, List<OnboardingStockInitialIngredientCommand> ingredients) {
        if (ingredients == null || ingredients.isEmpty()) {
            return;
        }

        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            List<StockInitialIngredientCommand> commandes = ingredients
                .stream()
                .map(ingredient ->
                    new StockInitialIngredientCommand(
                        ingredient.ingredientReferentielUuid(),
                        ingredient.quantite(),
                        ingredient.uniteStock()
                    )
                )
                .toList();

            ingredientStockService.initialiserStock(boulangerieUuid, commandes);

        } finally {
            BoulangerieContext.clear();
        }
    }
}
