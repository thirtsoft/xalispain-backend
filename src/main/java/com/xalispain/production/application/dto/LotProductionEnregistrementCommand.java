package com.xalispain.production.application.dto;

import java.util.UUID;

public record LotProductionEnregistrementCommand(
    UUID produitUuid,
    Integer quantiteProduite
) {
}
