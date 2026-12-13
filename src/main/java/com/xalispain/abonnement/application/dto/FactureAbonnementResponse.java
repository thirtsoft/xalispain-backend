package com.xalispain.abonnement.application.dto;


import com.xalispain.abonnement.domain.model.StatutFactureAbonnement;
import com.xalispain.shared.persistence.RecordStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record FactureAbonnementResponse(
    UUID uuid, UUID boulangerieUuid, UUID abonnementUuid, String numero,
    LocalDate dateEmission, LocalDate dateEcheance, BigDecimal montant,
    StatutFactureAbonnement statut, RecordStatus recordStatus
) {
}
