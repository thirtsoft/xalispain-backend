package com.xalispain.utilisateur.application.external;

import com.xalispain.utilisateur.application.external.dto.OnboardingRoleBoulangerieInfo;
import com.xalispain.utilisateur.application.service.RoleBoulangerService;
import com.xalispain.utilisateur.domain.model.RoleBoulangerie;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoleBoulangerExternalServiceImpl implements RoleBoulangerieExternalService {

    private final RoleBoulangerService roleBoulangerService;

    public RoleBoulangerExternalServiceImpl(RoleBoulangerService roleBoulangerService) {
        this.roleBoulangerService = roleBoulangerService;
    }

    @Override
    @Transactional
    public OnboardingRoleBoulangerieInfo creerRoleProprietaire(UUID boulangerieUuid) {
        RoleBoulangerie roleBoulangerie = roleBoulangerService.creerRoleProprietaire(boulangerieUuid);
        return new OnboardingRoleBoulangerieInfo(
            roleBoulangerie.getUuid(),
            roleBoulangerie.getCode(),
            roleBoulangerie.getLibelle()
        );
    }

    @Override
    @Transactional
    public OnboardingRoleBoulangerieInfo rechercherRoleProprietaire(
        UUID boulangerieUuid
    ) {
        RoleBoulangerie roleBoulangerie =
            roleBoulangerService.rechercherRoleProprietaire(boulangerieUuid);

        return toInfo(roleBoulangerie);
    }

    private OnboardingRoleBoulangerieInfo toInfo(
        RoleBoulangerie roleBoulangerie
    ) {
        return new OnboardingRoleBoulangerieInfo(
            roleBoulangerie.getUuid(),
            roleBoulangerie.getCode(),
            roleBoulangerie.getLibelle()
        );
    }
}
