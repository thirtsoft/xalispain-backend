package com.xalispain.shared.security;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.service.CommonService;
import com.xalispain.utilisateur.domain.model.ContexteAction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommonServiceTest {

    private final CommonService commonService =
        new CommonService();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doitRetournerUuidUtilisateurConnecte() {

        UUID utilisateurUuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        AuthenticatedUser user = new AuthenticatedUser(
            utilisateurUuid,
            boulangerieUuid,
            "GERANT",
            ContexteAction.BOULANGERIE,
            Set.of("PATIENT_READ"),
            null,
            null
        );

        AuthenticatedPrincipal principal =
            new AuthenticatedPrincipal(user);

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
            )
        );

        assertEquals(
            utilisateurUuid,
            commonService.getCurrentUserUuid()
        );
    }

    @Test
    void doitRetournerUuidBoulangerieConnectee() {

        UUID utilisateurUuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        AuthenticatedUser user = new AuthenticatedUser(
            utilisateurUuid,
            boulangerieUuid,
            "GERANT",
            ContexteAction.BOULANGERIE,
            Set.of("PATIENT_READ"),
            null,
            null
        );

        AuthenticatedPrincipal principal =
            new AuthenticatedPrincipal(user);

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
            )
        );

        assertEquals(
            boulangerieUuid,
            commonService.getCurrentBoulangerieUuid()
        );
    }

    @Test
    void doitRetournerRoleUtilisateurConnecte() {

        AuthenticatedUser user = new AuthenticatedUser(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "GERANT",
            ContexteAction.BOULANGERIE,
            Set.of("PATIENT_READ"),
            null,
            null
        );

        AuthenticatedPrincipal principal =
            new AuthenticatedPrincipal(user);

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
            )
        );

        assertEquals(
            "GERANT",
            commonService.getCurrentRole()
        );
    }

    @Test
    void doitRefuserAccesSiUtilisateurNonAuthentifie() {

        SecurityContextHolder.clearContext();

        BusinessException exception =
            assertThrows(
                BusinessException.class,
                commonService::getCurrentUserUuid
            );

        assertEquals(
            ErrorCode.UNAUTHORIZED,
            exception.getCode()
        );
    }

    @Test
    void doitRefuserAccesSiPrincipalInvalide() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "anonymous",
                null
            )
        );

        BusinessException exception =
            assertThrows(
                BusinessException.class,
                () -> commonService.getCurrentUserUuid()
            );

        assertEquals(
            ErrorCode.UNAUTHORIZED,
            exception.getCode()
        );
    }
}
