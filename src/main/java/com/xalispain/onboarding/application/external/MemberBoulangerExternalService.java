package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface MemberBoulangerExternalService {

    void creerMembreBoulangerie(
        UUID utilisateurUuid,
        UUID boulangerieUuid,
        UUID roleUuid
    );

    record MembreBoulangerieOnboardingInfo(
        UUID uuid,
        UUID utilisateurUuid,
        UUID boulangerieUuid,
        UUID roleUuid
    ) {
    }
}
