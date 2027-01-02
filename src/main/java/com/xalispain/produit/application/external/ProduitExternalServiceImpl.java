package com.xalispain.produit.application.external;

import com.xalispain.produit.application.dto.ProduitEnregistrementCommand;
import com.xalispain.produit.application.external.dto.ProduitOnboardingCommand;
import com.xalispain.produit.application.service.ProduitService;
import com.xalispain.produit.domain.model.Produit;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProduitExternalServiceImpl implements ProduitExternalService {

    private final ProduitService produitService;

    public ProduitExternalServiceImpl(ProduitService produitService) {
        this.produitService = produitService;
    }

    @Override
    @Transactional
    public List<ProduitOnboardingInfo> enregistrerDepuisOnboarding(
        UUID boulangerieUuid, List<ProduitOnboardingCommand> produits
    ) {
        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            List<ProduitEnregistrementCommand> commandes = produits
                .stream()
                .map(produit -> new ProduitEnregistrementCommand(
                    produit.code(),
                    produit.nom(),
                    produit.prix(),
                    produit.categorieProduitCode()
                ))
                .toList();

            List<Produit> produitsEnregistres = produitService.enregistrerDepuisOnboarding(
                boulangerieUuid, commandes
            );

            return produitsEnregistres
                .stream()
                .map(produit -> new ProduitOnboardingInfo(produit.getUuid(), produit.getCode()))
                .toList();

        } finally {
            BoulangerieContext.clear();
        }
    }
}
