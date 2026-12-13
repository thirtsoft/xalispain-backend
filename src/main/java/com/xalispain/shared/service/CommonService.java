package com.xalispain.shared.service;

import com.xalispain.shared.security.AuthenticatedPrincipal;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;


@Service
public class CommonService {

    public UUID getCurrentUserUuid() {
        return getAuthenticatedPrincipal().getUtilisateurUuid();
    }

    public UUID getCurrentBoulangerieUuid() {
        return getAuthenticatedPrincipal().getBoulangerieUuid();
    }

    public String getCurrentRole() {
        return getAuthenticatedPrincipal().getRole();
    }

    private AuthenticatedPrincipal getAuthenticatedPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal()
            instanceof AuthenticatedPrincipal principal)) {

            throw new BusinessException(
                ErrorCode.UNAUTHORIZED,
                "Utilisateur non authentifié."
            );
        }

        return principal;
    }
}
