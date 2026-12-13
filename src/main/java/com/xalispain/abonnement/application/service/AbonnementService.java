package com.xalispain.abonnement.application.service;

import com.xalispain.abonnement.application.dto.AbonnementResponse;
import com.xalispain.abonnement.application.dto.CreerAbonnementRequest;
import com.xalispain.abonnement.application.dto.ModifierStatutAbonnementRequest;
import com.xalispain.abonnement.domain.exception.AbonnementAlreadyActiveException;
import com.xalispain.abonnement.domain.exception.PlanAbonnementAlreadyUsedException;
import com.xalispain.abonnement.domain.model.Abonnement;
import com.xalispain.abonnement.domain.model.PlanAbonnement;
import com.xalispain.abonnement.domain.model.StatutAbonnement;
import com.xalispain.abonnement.infrastructure.persistence.AbonnementRepository;
import com.xalispain.abonnement.infrastructure.persistence.PlanAbonnementRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AbonnementService {

    private static final int DUREE_ESSAI_JOURS = 14;

    private static final List<StatutAbonnement> STATUTS_EN_COURS = List.of(
        StatutAbonnement.EN_PERIODE_ESSAI, StatutAbonnement.ACTIF, StatutAbonnement.SUSPENDU
    );

    private final AbonnementRepository abonnementRepository;
    private final PlanAbonnementRepository planRepository;

    public AbonnementService(AbonnementRepository abonnementRepository, PlanAbonnementRepository planRepository) {
        this.abonnementRepository = abonnementRepository;
        this.planRepository = planRepository;
    }

    @Transactional
    public AbonnementResponse creer(CreerAbonnementRequest request) {

        UUID boulangerieUuid = getCurrentBoulangerieUuid();

        PlanAbonnement plan = planRepository.findByUuid(request.planUuid())
            .filter(PlanAbonnement::isActif).orElseThrow(() ->
                new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, " " + request.planUuid())
            );

        if (abonnementRepository.existsByBoulangerieUuidAndStatutAbonnementIn(boulangerieUuid, STATUTS_EN_COURS)) {
            throw new AbonnementAlreadyActiveException(boulangerieUuid);
        }

        if (abonnementRepository.existsByBoulangerieUuidAndPlanAbonnementUuid(boulangerieUuid, request.planUuid())) {
            throw new PlanAbonnementAlreadyUsedException(boulangerieUuid, request.planUuid());
        }

        Abonnement abonnement = new Abonnement();

        abonnement.setPlanAbonnement(plan);
        abonnement.setDateDebut(request.dateDebut());
        abonnement.setDateFin(request.dateDebut().plusDays(DUREE_ESSAI_JOURS));
        abonnement.setStatutAbonnement(StatutAbonnement.EN_PERIODE_ESSAI);
        abonnement.setRecordStatus(RecordStatus.ACTIVE);
        Abonnement saved = abonnementRepository.saveAndFlush(abonnement);

        return toResponse(saved);
    }

    public AbonnementResponse rechercher(UUID uuid) {
        return toResponse(getEntity(uuid));
    }

    public AbonnementResponse rechercherActif() {
        UUID boulangerieUuid = getCurrentBoulangerieUuid();
        return abonnementRepository.findFirstByBoulangerieUuidAndStatutAbonnementInOrderByDateDebutDesc(
                boulangerieUuid, STATUTS_EN_COURS)
            .map(this::toResponse)
            .orElseThrow(() ->
                new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, " " + boulangerieUuid)
            );
    }

    @Transactional
    public AbonnementResponse modifierStatut(UUID uuid, ModifierStatutAbonnementRequest request) {
        Abonnement abonnement = getEntity(uuid);

        StatutAbonnement nouveauStatut = request.statut();

        if (STATUTS_EN_COURS.contains(nouveauStatut)
            && !STATUTS_EN_COURS.contains(abonnement.getStatutAbonnement())
            && abonnementRepository.existsByBoulangerieUuidAndStatutAbonnementIn(
            abonnement.getBoulangerieUuid(), STATUTS_EN_COURS)) {

            throw new AbonnementAlreadyActiveException(abonnement.getBoulangerieUuid());
        }

        abonnement.setStatutAbonnement(nouveauStatut);

        Abonnement saved = abonnementRepository.saveAndFlush(abonnement);

        return toResponse(saved);
    }

    private Abonnement getEntity(UUID uuid) {
        return abonnementRepository.findByUuid(uuid).orElseThrow(() ->
            new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Abonnement n'existe pas")
        );
    }

    private UUID getCurrentBoulangerieUuid() {
        UUID boulangerieUuid = BoulangerieContext.getBoulangerieUuid();
        if (boulangerieUuid == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Aucune boulangeire courante dans le TenantContext."
            );
        }
        return boulangerieUuid;
    }

    private AbonnementResponse toResponse(Abonnement abonnement) {
        return new AbonnementResponse(
            abonnement.getUuid(),
            abonnement.getBoulangerieUuid(),
            abonnement.getPlanAbonnement().getUuid(),
            abonnement.getDateDebut(),
            abonnement.getDateFin(),
            abonnement.getStatutAbonnement(),
            abonnement.getRecordStatus()
        );
    }
}
