package com.xalispain.produit.application.service;

import com.xalispain.produit.application.dto.StockInitialIngredientCommand;
import com.xalispain.produit.domain.model.IngredientBoulangerie;
import com.xalispain.produit.domain.model.MouvementStockIngredient;
import com.xalispain.produit.domain.model.StockIngredient;
import com.xalispain.produit.domain.model.TypeMouvementStock;
import com.xalispain.produit.infrastructure.persistence.IngredientBoulangerieRepository;
import com.xalispain.produit.infrastructure.persistence.MouvementStockIngredientRepository;
import com.xalispain.produit.infrastructure.persistence.StockIngredientRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.model.Unite;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class IngredientStockService {

    private static final BigDecimal FACTEUR_CONVERSION_PAR_DEFAUT = BigDecimal.ONE;

    private final IngredientBoulangerieRepository ingredientBoulangerieRepository;
    private final StockIngredientRepository stockIngredientRepository;
    private final MouvementStockIngredientRepository mouvementStockIngredientRepository;
    private final ReferentielRestService referentielRestService;

    public IngredientStockService(
        IngredientBoulangerieRepository ingredientBoulangerieRepository,
        StockIngredientRepository stockIngredientRepository,
        MouvementStockIngredientRepository mouvementStockIngredientRepository,
        ReferentielRestService referentielRestService
    ) {
        this.ingredientBoulangerieRepository =
            ingredientBoulangerieRepository;
        this.stockIngredientRepository =
            stockIngredientRepository;
        this.mouvementStockIngredientRepository =
            mouvementStockIngredientRepository;
        this.referentielRestService = referentielRestService;
    }

    @Transactional
    public void initialiserStock(
        UUID boulangerieUuid,
        List<StockInitialIngredientCommand> ingredients
    ) {
        verifierBoulangerie(boulangerieUuid);

        if (ingredients == null || ingredients.isEmpty()) {
            return;
        }

        for (StockInitialIngredientCommand command : ingredients) {
            synchroniserIngredient(boulangerieUuid, command);
        }
    }

    private void synchroniserIngredient(
        UUID boulangerieUuid,
        StockInitialIngredientCommand command
    ) {
        verifierCommand(command);

        referentielRestService.verifierIngredientExiste(
            command.ingredientReferentielUuid()
        );

        IngredientBoulangerie ingredientBoulangerie =
            ingredientBoulangerieRepository
                .findByBoulangerieUuidAndIngredientReferentielUuid(
                    boulangerieUuid,
                    command.ingredientReferentielUuid()
                )
                .orElseGet(() ->
                    creerIngredientBoulangerie(command)
                );

        mettreAJourConfigurationIngredient(
            ingredientBoulangerie,
            command.uniteStock()
        );

        StockIngredient stockIngredient =
            stockIngredientRepository
                .findByBoulangerieUuidAndIngredientBoulangerieUuid(
                    boulangerieUuid,
                    ingredientBoulangerie.getUuid()
                )
                .orElseGet(() ->
                    creerStockIngredient(
                        ingredientBoulangerie,
                        command.quantite()
                    )
                );

        synchroniserQuantiteInitiale(
            stockIngredient,
            command.quantite()
        );
    }

    private IngredientBoulangerie creerIngredientBoulangerie(
        StockInitialIngredientCommand command
    ) {
        Unite uniteStock = command.uniteStock();

        IngredientBoulangerie ingredient =
            IngredientBoulangerie.builder()
                .ingredientReferentielUuid(
                    command.ingredientReferentielUuid()
                )
                .uniteStock(uniteStock)
                .uniteConsommation(uniteStock)
                .facteurConversion(
                    FACTEUR_CONVERSION_PAR_DEFAUT
                )
                .coutUnitaireMoyen(null)
                .fournisseurUuid(null)
                .perissable(false)
                .dureeConservationJours(null)
                .actif(true)
                .build();

        return ingredientBoulangerieRepository.save(ingredient);
    }

    private void mettreAJourConfigurationIngredient(
        IngredientBoulangerie ingredientBoulangerie,
        Unite uniteStock
    ) {
        if (ingredientBoulangerie.getUniteStock() == uniteStock) {
            return;
        }

        ingredientBoulangerie.setUniteStock(uniteStock);
        ingredientBoulangerie.setUniteConsommation(uniteStock);
        ingredientBoulangerie.setFacteurConversion(
            FACTEUR_CONVERSION_PAR_DEFAUT
        );

        ingredientBoulangerieRepository.save(ingredientBoulangerie);
    }

    private StockIngredient creerStockIngredient(
        IngredientBoulangerie ingredientBoulangerie,
        BigDecimal quantite
    ) {
        StockIngredient stockIngredient =
            StockIngredient.builder()
                .ingredientBoulangerie(ingredientBoulangerie)
                .quantiteActuelle(quantite)
                .seuilAlerte(BigDecimal.ZERO)
                .stockSecurite(BigDecimal.ZERO)
                .consommationJournaliereMoyenne(null)
                .delaiApprovisionnementJours(null)
                .build();

        StockIngredient saved =
            stockIngredientRepository.save(stockIngredient);

        enregistrerMouvement(
            saved,
            TypeMouvementStock.STOCK_INITIAL,
            quantite,
            BigDecimal.ZERO,
            quantite
        );

        return saved;
    }

    private void synchroniserQuantiteInitiale(
        StockIngredient stockIngredient,
        BigDecimal nouvelleQuantite
    ) {
        BigDecimal ancienneQuantite =
            stockIngredient.getQuantiteActuelle();

        if (ancienneQuantite.compareTo(nouvelleQuantite) == 0) {
            return;
        }

        BigDecimal delta =
            nouvelleQuantite.subtract(ancienneQuantite);

        TypeMouvementStock type =
            delta.signum() > 0
                ? TypeMouvementStock.AJUSTEMENT_ENTREE
                : TypeMouvementStock.AJUSTEMENT_SORTIE;

        BigDecimal quantiteMouvement =
            delta.abs();

        stockIngredient.setQuantiteActuelle(nouvelleQuantite);

        stockIngredientRepository.save(stockIngredient);

        enregistrerMouvement(
            stockIngredient,
            type,
            quantiteMouvement,
            ancienneQuantite,
            nouvelleQuantite
        );
    }

    private void enregistrerMouvement(
        StockIngredient stockIngredient,
        TypeMouvementStock type,
        BigDecimal quantite,
        BigDecimal quantiteAvant,
        BigDecimal quantiteApres
    ) {
        MouvementStockIngredient mouvement =
            MouvementStockIngredient.builder()
                .stockIngredient(stockIngredient)
                .type(type)
                .quantite(quantite)
                .quantiteAvant(quantiteAvant)
                .quantiteApres(quantiteApres)
                .dateMouvement(LocalDateTime.now())
                .referenceUuid(null)
                .motif(
                    type == TypeMouvementStock.STOCK_INITIAL
                        ? "Stock initial"
                        : "Modification du stock initial"
                )
                .build();

        mouvementStockIngredientRepository.save(mouvement);
    }

    private void verifierBoulangerie(UUID boulangerieUuid) {
        if (boulangerieUuid == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "La boulangerie est obligatoire."
            );
        }
    }

    private void verifierCommand(
        StockInitialIngredientCommand command
    ) {
        if (command == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "L'ingrédient est obligatoire."
            );
        }

        if (command.ingredientReferentielUuid() == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "L'ingrédient est obligatoire."
            );
        }

        if (command.quantite() == null
            || command.quantite().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "La quantité initiale doit être supérieure à zéro."
            );
        }

        if (command.uniteStock() == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "L'unité de stock est obligatoire."
            );
        }
    }
}
