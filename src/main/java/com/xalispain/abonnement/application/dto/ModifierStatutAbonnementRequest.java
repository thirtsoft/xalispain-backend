package com.xalispain.abonnement.application.dto;

import com.xalispain.abonnement.domain.model.StatutAbonnement;
import jakarta.validation.constraints.NotNull;

public record ModifierStatutAbonnementRequest(@NotNull StatutAbonnement statut) {
}
