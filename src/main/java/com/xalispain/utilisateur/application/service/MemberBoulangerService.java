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

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class MemberBoulangerService {

    private final MembreBoulangerieRepository membreBoulangerieRepository;
    private final RoleBoulangerieRepository roleBoulangerieRepository;
    private final Clock clock;

    public MemberBoulangerService(
        MembreBoulangerieRepository membreBoulangerieRepository,
        RoleBoulangerieRepository roleBoulangerieRepository,
        Clock clock
    ) {
        this.membreBoulangerieRepository = membreBoulangerieRepository;
        this.roleBoulangerieRepository = roleBoulangerieRepository;
        this.clock = clock;
    }

    public void creerMembreBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid, UUID roleUuid) {
        if (membreBoulangerieRepository.existsByUtilisateurUuidAndBoulangerieUuid(
            utilisateurUuid, boulangerieUuid)) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "L'utilisateur est déjà membre de cette boulangerie."
            );
        }

        RoleBoulangerie roleBoulangerie = roleBoulangerieRepository
            .findByUuid(roleUuid)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Rôle boulangerie introuvable."
                )
            );

        if (!boulangerieUuid.equals(roleBoulangerie.getBoulangerieUuid())) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Le rôle n'appartient pas à cette boulangerie."
            );
        }

        MembreBoulangerie membre = new MembreBoulangerie();

        membre.setUtilisateurUuid(utilisateurUuid);
        membre.setBoulangerieUuid(boulangerieUuid);
        membre.setRole(roleBoulangerie);
        membre.setStatut(StatutMembre.ACTIF);
        membre.setDateDebut(LocalDate.now(clock));
        membre.setDateFin(null);

        membreBoulangerieRepository.save(membre);
    }
}
