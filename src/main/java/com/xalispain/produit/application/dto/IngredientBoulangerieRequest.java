package com.xalispain.produit.application.dto;

import com.xalispain.produit.domain.model.UniteConsommationIngredient;
import com.xalispain.produit.domain.model.UniteStockIngredient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record IngredientBoulangerieRequest(

    @NotNull(message = "L'ingrédient est obligatoire.")
    UUID ingredientReferentielUuid,

    @NotNull(message = "L'unité de stock est obligatoire.")
    UniteStockIngredient uniteStock,

    @NotNull(message = "L'unité de consommation est obligatoire.")
    UniteConsommationIngredient uniteConsommation,

    @NotNull(message = "Le facteur de conversion est obligatoire.")
    @DecimalMin(
        value = "0.001",
        message = "Le facteur de conversion doit être supérieur à zéro."
    )
    BigDecimal facteurConversion,

    boolean perissable,

    Integer dureeConservationJours,

    UUID fournisseurUuid
) {}
