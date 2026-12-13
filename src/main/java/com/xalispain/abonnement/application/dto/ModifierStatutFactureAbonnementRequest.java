package com.xalispain.abonnement.application.dto;

import com.xalispain.abonnement.domain.model.StatutFactureAbonnement;
import jakarta.validation.constraints.NotNull;

public record ModifierStatutFactureAbonnementRequest(@NotNull StatutFactureAbonnement statutFactureAbonnement) {
}
