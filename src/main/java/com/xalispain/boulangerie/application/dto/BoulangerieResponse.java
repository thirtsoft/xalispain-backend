package com.xalispain.boulangerie.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BoulangerieResponse(
    UUID uuid,
    String nom,
    String raisonSociale,
    String numeroIdentificationFiscal,
    String registreCommerce,
    String telephone,
    String email,
    String adresse,
    String ville,
    UUID paysUuid,
    UUID regionUuid,
    UUID deviseUuid,
    BigDecimal tauxTva
) {
}
