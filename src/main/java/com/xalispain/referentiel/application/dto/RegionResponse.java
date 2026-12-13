package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record RegionResponse(
    UUID uuid,
    String nom,
    String code,
    UUID paysUuid
) {
}
