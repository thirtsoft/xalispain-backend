package com.xalispain.referentiel.web.controller;

import com.xalispain.referentiel.application.dto.CategoryProduitResponse;
import com.xalispain.referentiel.application.dto.DeviseResponse;
import com.xalispain.referentiel.application.dto.IngredientReferentielResponse;
import com.xalispain.referentiel.application.dto.MoyenPaiementResponse;
import com.xalispain.referentiel.application.dto.PaysResponse;
import com.xalispain.referentiel.application.dto.RegionResponse;
import com.xalispain.referentiel.application.service.CategoryProduitService;
import com.xalispain.referentiel.application.service.DeviseService;
import com.xalispain.referentiel.application.service.IngredientReferentielService;
import com.xalispain.referentiel.application.service.MoyenPaiementService;
import com.xalispain.referentiel.application.service.PaysService;
import com.xalispain.referentiel.application.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/referentiels")
@RequiredArgsConstructor
public class ReferentielController {

    private final PaysService paysService;
    private final RegionService regionService;
    private final DeviseService deviseService;
    private final MoyenPaiementService moyenPaiementService;
    private final CategoryProduitService categoryProduitService;
    private final IngredientReferentielService ingredientReferentielService;

    @GetMapping("/pays")
    public List<PaysResponse> listerPays() {
        return paysService.listerPays();
    }

    @GetMapping("/pays/{paysUuid}/regions")
    public List<RegionResponse> listerRegionsParPays(@PathVariable UUID paysUuid) {
        return regionService.listerRegionsParPays(paysUuid);
    }

    @GetMapping("/devises")
    public List<DeviseResponse> listerDevises() {
        return deviseService.listerDevises();
    }

    @GetMapping("/categories-produit")
    public List<CategoryProduitResponse> listerCategoryProduit() {
        return categoryProduitService.listerCategoryProduits();
    }

    @GetMapping("/moyens-paiements")
    public List<MoyenPaiementResponse> listerMoyenPaiement() {
        return moyenPaiementService.listerMoyenPaiements();
    }

    @GetMapping("/ingredients-referentiel")
    public List<IngredientReferentielResponse> listerIngredientsReferentiel() {
        return ingredientReferentielService.listerIngredientReferentiel();
    }


}
