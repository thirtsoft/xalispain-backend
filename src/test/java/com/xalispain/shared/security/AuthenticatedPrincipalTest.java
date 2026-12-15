package com.xalispain.shared.security;

import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.utilisateur.domain.model.ContexteAction;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticatedPrincipalTest {

    @Test
    void doitExposerLIdentiteEtLesActions() {

        UUID utilisateurUuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        AuthenticatedUser user = new AuthenticatedUser(
            utilisateurUuid,
            boulangerieUuid,
            "BOULANGER",
            ContexteAction.BOULANGERIE,
            Set.of(
                "PATIENT_READ",
                "PATIENT_WRITE"
            ),
            OnboardingStatus.EN_COURS,
            OnboardingStepCode.CHOIX_ROLE
        );

        AuthenticatedPrincipal principal =
            new AuthenticatedPrincipal(user);

        assertThat(principal.getUsername())
            .isEqualTo(utilisateurUuid.toString());

        assertThat(principal.getUtilisateurUuid())
            .isEqualTo(utilisateurUuid);

        assertThat(principal.getBoulangerieUuid())
            .isEqualTo(boulangerieUuid);

        assertThat(principal.getRole())
            .isEqualTo("BOULANGER");

        assertThat(principal.getActions())
            .containsExactlyInAnyOrder(
                "PATIENT_READ",
                "PATIENT_WRITE"
            );
    }
}
