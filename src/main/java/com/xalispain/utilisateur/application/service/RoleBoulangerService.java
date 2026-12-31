package com.xalispain.utilisateur.application.service;

import com.xalispain.onboarding.application.external.RoleBoulangerExternalService;
import com.xalispain.utilisateur.domain.model.RoleBoulangerie;
import com.xalispain.utilisateur.domain.model.RoleCode;
import com.xalispain.utilisateur.infrastructure.persistence.RoleBoulangerieRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoleBoulangerService implements RoleBoulangerExternalService {

    private static final String ROLE_PROPRIETAIRE = RoleCode.PROPRIETAIRE.name();
    private static final String LIBELLE_PROPRIETAIRE = "Role Propriétaire";

    private final RoleBoulangerieRepository repository;

    public RoleBoulangerService(RoleBoulangerieRepository repository) {
        this.repository = repository;
    }

    @Override
    public RoleBoulangerOnboardingInfo creerRoleProprietaire(UUID boulangerieUuid) {
        RoleBoulangerie role = repository.findByBoulangerieUuidAndCode(
                boulangerieUuid, ROLE_PROPRIETAIRE
            )
            .orElseGet(() -> {
                RoleBoulangerie nouveauRole = new RoleBoulangerie();
                nouveauRole.setBoulangerieUuid(boulangerieUuid);
                nouveauRole.setCode(ROLE_PROPRIETAIRE);
                nouveauRole.setLibelle(LIBELLE_PROPRIETAIRE);
                nouveauRole.setSysteme(true);

                return repository.save(nouveauRole);
            });

        return new RoleBoulangerOnboardingInfo(
            role.getUuid(), role.getCode(), role.getLibelle()
        );
    }
}
