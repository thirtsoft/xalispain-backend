package com.xalispain.boulangerie.application.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record ModifierParametresBoulangerieRequest(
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
