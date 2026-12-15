package com.xalispain.utilisateur.application.dto;

import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;

import java.util.UUID;

public record UtilisateurResponse(
    UUID uuid,
    String nom,
    String prenom,
    String mobile,
    String email,
    ProviderAuthentification providerAuthentification,
    RecordStatus recordStatus
) {
}
