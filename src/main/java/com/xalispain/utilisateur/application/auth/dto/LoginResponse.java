package com.xalispain.utilisateur.application.auth.dto;


import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.utilisateur.domain.model.ContexteAction;

import java.util.Set;
import java.util.UUID;

public record LoginResponse(
    String token,
    String type,
    UUID utilisateurUuid,
    UUID boulangerieUuid,
    String role,
    ContexteAction contexte,
    Set<String> actions,
    OnboardingStatus onboardingStatus,
    OnboardingStepCode onboardingStep
) {
    public LoginResponse {
        actions = actions == null ? Set.of() : Set.copyOf(actions);
    }

    @Override
    public Set<String> actions() {
        return Set.copyOf(actions);
    }
}
