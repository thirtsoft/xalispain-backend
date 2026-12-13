package com.xalispain.utilisateur.application.dto;

import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.utilisateur.domain.model.TypeRole;

import java.util.UUID;

public record RoleResponse(
    UUID uuid,
    String code,
    String libelle,
    TypeRole typeRole,
    RecordStatus recordStatus) {
}
