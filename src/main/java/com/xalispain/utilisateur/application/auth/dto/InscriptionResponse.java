package com.xalispain.utilisateur.application.auth.dto;

import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;

import java.util.UUID;

public record InscriptionResponse(
    UUID utilisateurUuid,
    String nom,
    String prenom,
    String email,
    ProviderAuthentification providerAuthentification,
    boolean onboardingRequis,
    RecordStatus recordStatus
) {
}
