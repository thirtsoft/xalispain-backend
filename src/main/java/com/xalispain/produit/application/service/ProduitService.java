package com.xalispain.produit.application.service;

import com.xalispain.produit.application.external.ProduitOnboardingCommand;
import com.xalispain.produit.application.external.ProduitRestService;
import com.xalispain.produit.domain.model.Produit;
import com.xalispain.produit.infrastructure.persistence.ProduitRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.utilis.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final ReferentielRestService referentielService;

    public ProduitService(
        ProduitRepository produitRepository,
        ReferentielRestService referentielService
    ) {
        this.produitRepository = produitRepository;
        this.referentielService = referentielService;
    }

    @Transactional
    public List<ProduitRestService.ProduitOnboardingInfo> enregistrerDepuisOnboarding(
        UUID boulangerieUuid, List<ProduitOnboardingCommand> produits
    ) {
        verifierBoulangerie(boulangerieUuid);
        verifierProduits(produits);
        verifierCodesUniques(produits);

        return produits.stream()
            .map(produit ->
                enregistrerOuModifierProduit(boulangerieUuid, produit))
            .toList();
    }

    private ProduitRestService.ProduitOnboardingInfo enregistrerOuModifierProduit(
        UUID boulangerieUuid,
        ProduitOnboardingCommand request
    ) {
        String code = StringUtils.normaliserChamps(request.code());

        Produit produit = produitRepository.findByBoulangerieUuidAndCode(
            boulangerieUuid, code).orElseGet(Produit::new);

        if (produit.getUuid() == null) {
            initialiserNouveauProduit(produit, boulangerieUuid, code);
        }

        produit.setNom(StringUtils.normaliserChamps(request.nom()));
        produit.setPrixVente(BigDecimal.valueOf(request.prix()));
        produit.setUnite(StringUtils.normaliserChamps(request.unite()));
        produit.setCategorieProduitUuid(getCategorieProduitUuid(request.categorieProduitCode()));

        Produit saved = produitRepository.save(produit);

        return new ProduitRestService.ProduitOnboardingInfo(saved.getUuid(), saved.getCode());
    }

    private void initialiserNouveauProduit(Produit produit, UUID boulangerieUuid, String code) {
        produit.setBoulangerieUuid(boulangerieUuid);
        produit.setCode(code);

        produit.setEstRevendu(false);
        produit.setGereStock(true);
        produit.setStockActuel(BigDecimal.ZERO);
        produit.setSeuilAlerte(BigDecimal.ZERO);
        produit.setActif(true);
    }

    private void verifierBoulangerie(UUID boulangerieUuid) {
        if (boulangerieUuid == null) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "La boulangerie est obligatoire pour enregistrer les produits."
            );
        }
    }

    private void verifierProduits(List<ProduitOnboardingCommand> produits) {
        if (produits == null || produits.isEmpty()) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "Au moins un produit doit être renseigné."
            );
        }
    }

    private void verifierCodesUniques(List<ProduitOnboardingCommand> produits) {
        Set<String> codes = new HashSet<>();
        for (ProduitOnboardingCommand produit : produits) {
            String code = StringUtils.normaliserChamps(produit.code());

            if (!codes.add(code)) {
                throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "Le produit '" + code
                        + "' est présent plusieurs fois."
                );
            }
        }
    }

    private UUID getCategorieProduitUuid(String code) {
        String codeNormalise = StringUtils.normaliserChamps(code);

        if (codeNormalise == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Le code de la catégorie produit est obligatoire."
            );
        }

        return referentielService.recupererCategorieProduitUUID(codeNormalise);
    }
}
