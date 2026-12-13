package com.xalispain.utilisateur.application.auth.dto;


import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.utilisateur.domain.model.TypeRole;

import java.util.Set;
import java.util.UUID;

public record LoginResponse(
    String token,
    String type,
    UUID utilisateurUuid,
    UUID boulangerieUuid,
    String role,
    TypeRole typeRole,
    Set<String> permissions,
    OnboardingStatus onboardingStatus,
    OnboardingStepCode onboardingStep
) {
    public LoginResponse {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    @Override
    public Set<String> permissions() {
        return Set.copyOf(permissions);
    }
}
