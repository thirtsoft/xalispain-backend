package com.xalispain.produit.application.dto;

import com.xalispain.produit.domain.model.UniteConsommationConsommable;
import com.xalispain.produit.domain.model.UniteStockConsommable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ConsommableBoulangerieRequest(

    @NotNull(message = "Le consommable est obligatoire.")
    UUID consommableReferentielUuid,

    @NotNull(message = "L'unité de stock est obligatoire.")
    UniteStockConsommable uniteStock,

    @NotNull(message = "L'unité de consommation est obligatoire.")
    UniteConsommationConsommable uniteConsommation,

    @NotNull(message = "Le facteur de conversion est obligatoire.")
    @DecimalMin(
        value = "0.001",
        message = "Le facteur de conversion doit être supérieur à zéro."
    )
    BigDecimal facteurConversion,

    UUID fournisseurUuid
) {}
