package com.xalispain.boulangerie.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BoulangerieListResponse(
    UUID uuid,
    String nom,
    String raisonSociale,
    String telephone,
    String email,
    String adresse,
    String region,
    String devise,
    BigDecimal tauxTva
) {
}
