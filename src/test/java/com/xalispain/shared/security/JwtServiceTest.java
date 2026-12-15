package com.xalispain.shared.security;

import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.shared.config.JwtProperties;
import com.xalispain.utilisateur.domain.model.ContexteAction;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET =
        "01234567890123456789012345678901";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties =
            new JwtProperties(
                SECRET,
                Duration.ofHours(24)
            );

        SecretKey signingKey =
            createSigningKey(SECRET);

        jwtService = new JwtService(
            properties,
            signingKey
        );
    }

    @Test
    void doitGenererEtRelireUnToken() {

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

        String token =
            jwtService.generateToken(user);

        assertThat(token)
            .isNotBlank();

        AuthenticatedUser result =
            jwtService.parseUser(token);

        assertThat(result.utilisateurUuid())
            .isEqualTo(utilisateurUuid);

        assertThat(result.boulangerieUuid())
            .isEqualTo(boulangerieUuid);

        assertThat(result.role())
            .isEqualTo("BOULANGER");

        assertThat(result.contexte())
            .isEqualTo(ContexteAction.BOULANGERIE);

        assertThat(result.actions())
            .containsExactlyInAnyOrder(
                "PATIENT_READ",
                "PATIENT_WRITE"
            );

        assertThat(result.onboardingStatus())
            .isEqualTo(OnboardingStatus.EN_COURS);

        assertThat(result.onboardingStep())
            .isEqualTo(OnboardingStepCode.CHOIX_ROLE);
    }

    @Test
    void doitAccepterUnUtilisateurSansBoulangerieNiRole() {

        UUID utilisateurUuid =
            UUID.randomUUID();

        AuthenticatedUser user =
            new AuthenticatedUser(
                utilisateurUuid,
                null,
                null,
                null,
                Set.of(),
                OnboardingStatus.EN_COURS,
                OnboardingStepCode.CHOIX_ROLE
            );

        String token =
            jwtService.generateToken(user);

        AuthenticatedUser result =
            jwtService.parseUser(token);

        assertThat(result.utilisateurUuid())
            .isEqualTo(utilisateurUuid);

        assertThat(result.boulangerieUuid())
            .isNull();

        assertThat(result.role())
            .isNull();

        assertThat(result.contexte())
            .isNull();

        assertThat(result.actions())
            .isEmpty();

        assertThat(result.onboardingStatus())
            .isEqualTo(OnboardingStatus.EN_COURS);

        assertThat(result.onboardingStep())
            .isEqualTo(OnboardingStepCode.CHOIX_ROLE);
    }

    @Test
    void doitAccepterUnUtilisateurAvecOnboardingTermine() {

        UUID utilisateurUuid =
            UUID.randomUUID();

        UUID boulangerieUuid =
            UUID.randomUUID();

        AuthenticatedUser user =
            new AuthenticatedUser(
                utilisateurUuid,
                boulangerieUuid,
                "GERANT",
                ContexteAction.BOULANGERIE,
                Set.of("PATIENT_READ"),
                OnboardingStatus.TERMINE,
                OnboardingStepCode.VALIDATION
            );

        String token =
            jwtService.generateToken(user);

        AuthenticatedUser result =
            jwtService.parseUser(token);

        assertThat(result.onboardingStatus())
            .isEqualTo(OnboardingStatus.TERMINE);

        assertThat(result.onboardingStep())
            .isEqualTo(OnboardingStepCode.VALIDATION);
    }

    @Test
    void doitRefuserUnTokenInvalide() {

        assertThatThrownBy(
            () -> jwtService.parseUser("token-invalide")
        ).isInstanceOf(Exception.class);
    }

    private static SecretKey createSigningKey(
        String secret
    ) {
        return Keys.hmacShaKeyFor(
            secret.getBytes(StandardCharsets.UTF_8)
        );
    }
}
