package com.xalispain.utilisateur.application.dto;

import com.xalispain.shared.persistence.RecordStatus;

import java.util.UUID;

public record PermissionResponse(

    UUID uuid,
    String code,
    String libelle,
    RecordStatus recordStatus) {
}
