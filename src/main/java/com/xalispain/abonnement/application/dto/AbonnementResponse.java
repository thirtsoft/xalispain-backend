package com.xalispain.abonnement.application.dto;

import com.xalispain.abonnement.domain.model.StatutAbonnement;
import com.xalispain.shared.persistence.RecordStatus;

import java.time.LocalDate;
import java.util.UUID;

public record AbonnementResponse(
    UUID uuid, UUID boulangerieUuid, UUID planUuid, LocalDate dateDebut,
    LocalDate dateFin, StatutAbonnement statut, RecordStatus recordStatus
) {
}
