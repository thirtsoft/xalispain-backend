package com.xalispain.abonnement.application.service;

import com.xalispain.abonnement.application.dto.CreerFonctionnalitePlanAbonnementRequest;
import com.xalispain.abonnement.application.dto.FonctionnalitePlanAbonnementResponse;
import com.xalispain.abonnement.application.dto.ModifierFonctionnalitePlanAbonnementRequest;
import com.xalispain.abonnement.domain.exception.FonctionnaliteAlreadyExistsException;
import com.xalispain.abonnement.domain.model.FonctionnalitePlanAbonnement;
import com.xalispain.abonnement.domain.model.PlanAbonnement;
import com.xalispain.abonnement.infrastructure.persistence.FonctionnalitePlanAbonnementRepository;
import com.xalispain.abonnement.infrastructure.persistence.PlanAbonnementRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.persistence.RecordStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class FonctionnalitePlanAbonnementService {

    private final FonctionnalitePlanAbonnementRepository fonctionnaliteRepository;
    private final PlanAbonnementRepository planRepository;

    public FonctionnalitePlanAbonnementService(
        FonctionnalitePlanAbonnementRepository fonctionnaliteRepository,
        PlanAbonnementRepository planRepository) {
        this.fonctionnaliteRepository = fonctionnaliteRepository;
        this.planRepository = planRepository;
    }

    @Transactional
    public FonctionnalitePlanAbonnementResponse creer(
        UUID planUuid,
        CreerFonctionnalitePlanAbonnementRequest request) {
        PlanAbonnement plan = verifierPlan(planUuid);
        String code = normalizeCode(request.code());

        if (fonctionnaliteRepository
            .existsByPlanAbonnementUuidAndCodeIgnoreCase(planUuid, code)) {
            throw new FonctionnaliteAlreadyExistsException(planUuid, code);
        }

        FonctionnalitePlanAbonnement fonctionnalite =
            new FonctionnalitePlanAbonnement();
        fonctionnalite.setPlanAbonnement(plan);
        fonctionnalite.setCode(code);
        fonctionnalite.setNom(request.nom().trim());
        fonctionnalite.setDescription(normalizeNullable(request.description()));
        fonctionnalite.setActif(true);
        fonctionnalite.setRecordStatus(RecordStatus.ACTIVE);

        FonctionnalitePlanAbonnement saved =
            fonctionnaliteRepository.save(fonctionnalite);

        return toResponse(saved);
    }

    public List<FonctionnalitePlanAbonnementResponse> listerActives(UUID planUuid) {
        verifierPlan(planUuid);

        return fonctionnaliteRepository
            .findAllByPlanAbonnementUuidAndActifTrueOrderByNomAsc(planUuid)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public FonctionnalitePlanAbonnementResponse modifier(
        UUID uuid,
        ModifierFonctionnalitePlanAbonnementRequest request) {
        FonctionnalitePlanAbonnement fonctionnalite =
            fonctionnaliteRepository.findByUuid(uuid)
                .orElseThrow(() -> new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Fonctionnalité not found"));

        fonctionnalite.setNom(request.nom().trim());
        fonctionnalite.setDescription(normalizeNullable(request.description()));
        fonctionnalite.setActif(request.actif());

        return toResponse(fonctionnaliteRepository.save(fonctionnalite));
    }

    private PlanAbonnement verifierPlan(UUID uuid) {
        return planRepository.findByUuid(uuid)
            .orElseThrow(() -> new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Plan not found"));
    }

    private FonctionnalitePlanAbonnementResponse toResponse(
        FonctionnalitePlanAbonnement fonctionnalite) {
        return new FonctionnalitePlanAbonnementResponse(
            fonctionnalite.getUuid(),
            fonctionnalite.getPlanAbonnement().getUuid(),
            fonctionnalite.getCode(),
            fonctionnalite.getNom(),
            fonctionnalite.getDescription(),
            fonctionnalite.isActif(),
            fonctionnalite.getRecordStatus()
        );
    }

    private String normalizeCode(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        return normalized.isBlank() ? null : normalized;
    }
}
