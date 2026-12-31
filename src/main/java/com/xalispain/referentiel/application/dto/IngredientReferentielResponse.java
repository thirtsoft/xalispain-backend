package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record IngredientReferentielResponse(
    UUID uuid,
    String code,
    String nom,
    boolean actif
) {}
