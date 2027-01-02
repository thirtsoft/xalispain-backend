package com.xalispain.produit.application.external;

import com.xalispain.produit.application.external.dto.ProduitOnboardingCommand;

import java.util.List;
import java.util.UUID;

public interface ProduitExternalService {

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
