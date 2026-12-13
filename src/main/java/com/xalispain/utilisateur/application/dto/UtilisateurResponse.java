package com.xalispain.utilisateur.application.dto;

import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;

import java.util.UUID;

public record UtilisateurResponse(
    UUID uuid,
    UUID boulangerieUuid,
    UUID roleUuid,
    String roleCode,
    String nom,
    String prenom,
    String email,
    ProviderAuthentification providerAuthentification,
    RecordStatus recordStatus) {
}
