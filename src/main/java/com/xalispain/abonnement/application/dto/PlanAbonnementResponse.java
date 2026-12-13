package com.xalispain.abonnement.application.dto;

import com.xalispain.shared.persistence.RecordStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PlanAbonnementResponse(
    UUID uuid, String code, String nom, String description, BigDecimal prixMensuel,
    Integer nombreUtilisateursMax, boolean actif, RecordStatus recordStatus
) {
}
