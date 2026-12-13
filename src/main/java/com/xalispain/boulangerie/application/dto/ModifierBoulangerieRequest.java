package com.xalispain.boulangerie.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ModifierBoulangerieRequest(

    @NotBlank
    String nom,

    String raisonSociale,

    String numeroIdentificationFiscal,

    String registreCommerce,

    String telephone,

    @Email
    String email,

    String adresse,

    String ville,

    @NotNull
    UUID paysUuid,

    UUID regionUuid,

    @NotNull
    UUID deviseUuid,

    BigDecimal tauxTva
) {
}
