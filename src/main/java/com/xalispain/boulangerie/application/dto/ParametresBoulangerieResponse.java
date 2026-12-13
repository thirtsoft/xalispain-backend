package com.xalispain.boulangerie.application.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

public record ParametresBoulangerieResponse(
    UUID uuid,
    UUID boulangerieUuid,
    LocalTime heureOuverture,
    LocalTime heureFermeture,
    LocalTime heureDebutSolde,
    LocalTime heureFinSolde,
    BigDecimal objectifYieldFarine,
    BigDecimal seuilAlerteEcartCaisse,
    int nbCaissesPhysiques,
    boolean moduleLivreursActif,
    boolean moduleRestaurantsActif,
    boolean moduleEvenementielActif,
    boolean moduleConsommablesActif
) {
}
