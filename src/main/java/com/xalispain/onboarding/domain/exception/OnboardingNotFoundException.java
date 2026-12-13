package com.xalispain.onboarding.domain.exception;

import com.xalispain.shared.exception.ResourceNotFoundException;

import java.util.UUID;

public class OnboardingNotFoundException
        extends ResourceNotFoundException {

    public OnboardingNotFoundException(UUID utilisateurUuid) {
        super(
                "Onboarding introuvable pour l'utilisateur : "
                        + utilisateurUuid
        );
    }
}
