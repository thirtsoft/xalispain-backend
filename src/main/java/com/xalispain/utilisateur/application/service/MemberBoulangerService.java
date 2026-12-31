package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.utilisateur.domain.model.MembreBoulangerie;
import com.xalispain.utilisateur.domain.model.RoleBoulangerie;
import com.xalispain.utilisateur.domain.model.StatutMembre;
import com.xalispain.utilisateur.infrastructure.persistence.MembreBoulangerieRepository;
import com.xalispain.utilisateur.infrastructure.persistence.RoleBoulangerieRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MemberBoulangerService {

    private final MembreBoulangerieRepository membreBoulangerieRepository;
    private final RoleBoulangerieRepository roleBoulangerieRepository;

    public MemberBoulangerService(
        MembreBoulangerieRepository membreBoulangerieRepository,
        RoleBoulangerieRepository roleBoulangerieRepository
    ) {
        this.membreBoulangerieRepository = membreBoulangerieRepository;
        this.roleBoulangerieRepository = roleBoulangerieRepository;
    }

    public void creerMembreBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid, UUID roleUuid) {
        if (membreBoulangerieRepository.existsByUtilisateurUuidAndBoulangerieUuid(
            utilisateurUuid, boulangerieUuid
        )) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "L'utilisateur est déjà membre de cette boulangerie"
            );
        }

        RoleBoulangerie roleBoulangerie = roleBoulangerieRepository
            .findByUuid(roleUuid)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Role boulanger pour onboarding introuvable."));


        MembreBoulangerie membre = new MembreBoulangerie();

        membre.setUtilisateurUuid(utilisateurUuid);
        membre.setBoulangerieUuid(boulangerieUuid);
        membre.setRole(roleBoulangerie);
        membre.setStatut(StatutMembre.ACTIF);

        membreBoulangerieRepository.save(membre);
    }
}
