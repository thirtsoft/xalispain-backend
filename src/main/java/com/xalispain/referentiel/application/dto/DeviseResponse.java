package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record DeviseResponse(
    UUID uuid,
    String code,
    String nom,
    String symbole,
    int nombreDecimales
) {
}
