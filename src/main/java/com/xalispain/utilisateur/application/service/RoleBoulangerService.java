package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.utilisateur.domain.model.RoleBoulangerie;
import com.xalispain.utilisateur.infrastructure.persistence.RoleBoulangerieRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static com.xalispain.shared.utilis.Constants.LIBELLE_ROLE_PROPRIETAIRE;
import static com.xalispain.shared.utilis.Constants.ROLE_PROPRIETAIRE_BOULANGERIE;

@Service
public class RoleBoulangerService {

    private final RoleBoulangerieRepository repository;

    public RoleBoulangerService(RoleBoulangerieRepository repository) {
        this.repository = repository;
    }

    public RoleBoulangerie creerRoleProprietaire(UUID boulangerieUuid) {
        return repository.save(repository.findByBoulangerieUuidAndCode(
                boulangerieUuid, ROLE_PROPRIETAIRE_BOULANGERIE
            )
            .orElseGet(() -> {
                RoleBoulangerie nouveauRole = new RoleBoulangerie();
                nouveauRole.setBoulangerieUuid(boulangerieUuid);
                nouveauRole.setCode(ROLE_PROPRIETAIRE_BOULANGERIE);
                nouveauRole.setLibelle(LIBELLE_ROLE_PROPRIETAIRE);
                nouveauRole.setSysteme(true);

                return repository.save(nouveauRole);
            }));

    }

    public RoleBoulangerie rechercherRoleProprietaire(UUID boulangerieUuid) {
        return repository.findByBoulangerieUuidAndCode(
                boulangerieUuid,
                ROLE_PROPRIETAIRE_BOULANGERIE
            )
            .orElseThrow(() ->
                new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Rôle propriétaire introuvable pour cette boulangerie."
                )
            );
    }
}
