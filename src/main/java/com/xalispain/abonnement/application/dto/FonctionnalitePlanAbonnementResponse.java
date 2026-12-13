package com.xalispain.abonnement.application.dto;

import com.xalispain.shared.persistence.RecordStatus;

import java.util.UUID;

public record FonctionnalitePlanAbonnementResponse(
    UUID uuid, UUID planUuid, String code, String nom, String description,
    boolean actif, RecordStatus recordStatus
) {
}
