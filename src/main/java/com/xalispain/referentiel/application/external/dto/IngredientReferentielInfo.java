package com.xalispain.referentiel.application.external.dto;

import com.xalispain.shared.model.Unite;

import java.math.BigDecimal;
import java.util.UUID;

public record IngredientReferentielInfo(
    UUID uuid,
    String code,
    String libelle,
    Unite uniteStock,
    Unite uniteConsommation,
    BigDecimal facteurConversion,
    boolean perissable,
    Integer dureeConservationJours
) {}
