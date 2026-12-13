package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record PaysResponse(
    UUID uuid,
    String nom,
    String code
) {
}
