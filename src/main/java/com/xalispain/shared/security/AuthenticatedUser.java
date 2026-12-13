package com.xalispain.shared.security;

import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;

import java.util.Set;
import java.util.UUID;

public record AuthenticatedUser(
    UUID utilisateurUuid,
    UUID boulangerieUuid,
    String role,
    Set<String> permissions,
    OnboardingStatus onboardingStatus,
    OnboardingStepCode onboardingStep
) {

    public AuthenticatedUser {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    @Override
    public Set<String> permissions() {
        return Set.copyOf(permissions);
    }
}
