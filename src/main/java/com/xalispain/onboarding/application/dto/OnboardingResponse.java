package com.xalispain.onboarding.application.dto;

import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;

import java.time.Instant;
import java.util.UUID;

public record OnboardingResponse(
        UUID uuid,
        UUID utilisateurUuid,
        UUID boulangerieUuid,
        UUID roleUuid,
        String nomBoulangerie,
        String telephoneBoulangerie,
        String emailBoulangerie,
        String adresseBoulangerie,
        UUID planUuid,
        OnboardingStatus onboardingStatus,
        OnboardingStepCode currentStep,
        Instant startedAt,
        Instant completedAt,
        Instant lastActivityAt,
        String errorCode,
        String errorMessage
) {
}