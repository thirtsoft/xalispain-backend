package com.xalispain.produit.application.external;

import com.xalispain.produit.application.service.ProduitService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProduitRestServiceImpl implements ProduitRestService {

    private final ProduitService produitService;

    public ProduitRestServiceImpl(ProduitService produitService) {
        this.produitService = produitService;
    }

    @Override
    @Transactional
    public List<ProduitOnboardingInfo> enregistrerDepuisOnboarding(
        UUID boulangerieUuid,
        List<ProduitOnboardingCommand> produits
    ) {
        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            return produitService.enregistrerDepuisOnboarding(boulangerieUuid, produits);

        } finally {
            BoulangerieContext.clear();
        }
    }
}
