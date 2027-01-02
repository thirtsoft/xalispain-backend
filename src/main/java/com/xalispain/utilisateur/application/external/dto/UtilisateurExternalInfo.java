package com.xalispain.utilisateur.application.external.dto;

import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.shared.persistence.RecordStatus;

import java.util.UUID;

public record UtilisateurExternalInfo(
    UUID uuid,
    String nom,
    String prenom,
    String mobile,
    String email,
    ProviderAuthentification providerAuthentification,
    RecordStatus recordStatus
) {
}
