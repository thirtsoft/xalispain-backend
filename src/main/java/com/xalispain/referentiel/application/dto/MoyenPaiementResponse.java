package com.xalispain.referentiel.application.dto;

import java.util.UUID;

public record MoyenPaiementResponse(
    UUID uuid,
    String code,
    String libelle
) {
}
