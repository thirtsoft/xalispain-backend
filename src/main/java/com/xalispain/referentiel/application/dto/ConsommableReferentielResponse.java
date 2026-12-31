package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record ConsommableReferentielResponse(
    UUID uuid,
    String code,
    String nom,
    boolean actif
) {
}
