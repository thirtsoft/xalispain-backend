package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record CategoryProduitResponse(
    UUID uuid,
    String code,
    String libelle
) {
}
