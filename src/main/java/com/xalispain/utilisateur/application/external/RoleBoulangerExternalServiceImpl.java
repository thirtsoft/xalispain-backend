package com.xalispain.utilisateur.application.external;

import com.xalispain.onboarding.application.external.RoleBoulangerExternalService;
import com.xalispain.utilisateur.application.service.RoleBoulangerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoleBoulangerExternalServiceImpl
    implements RoleBoulangerExternalService {

    private final RoleBoulangerService roleBoulangerService;

    public RoleBoulangerExternalServiceImpl(
        RoleBoulangerService roleBoulangerService
    ) {
        this.roleBoulangerService = roleBoulangerService;
    }

    @Override
    @Transactional
    public RoleBoulangerOnboardingInfo creerRoleProprietaire(UUID boulangerieUuid) {
        return roleBoulangerService.creerRoleProprietaire(boulangerieUuid);
    }
}
