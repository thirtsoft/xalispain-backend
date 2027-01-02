package com.xalispain.utilisateur.application.external.dto;

import java.util.UUID;

public record OnboardingRoleBoulangerieInfo(
    UUID uuid,
    String code,
    String libelle
) {

}
