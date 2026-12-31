package com.xalispain.produit.application.external;

import java.util.List;
import java.util.UUID;

public interface ProduitRestService {

    List<ProduitOnboardingInfo> enregistrerDepuisOnboarding(
        UUID boulangerieUuid,
        List<ProduitOnboardingCommand> produits
    );

    record ProduitOnboardingInfo(
        UUID uuid,
        String code
    ) {
    }
}
