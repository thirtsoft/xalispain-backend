package com.xalispain.onboarding.application.service;

import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingPlanRequest;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifFonctionnaliteResponse;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifResponse;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.dto.OnboardingRoleRequest;
import com.xalispain.onboarding.application.external.AbonnementExternalService;
import com.xalispain.onboarding.application.external.BoulangerieExternalService;
import com.xalispain.onboarding.application.external.PlanAbonnementExternalService;
import com.xalispain.onboarding.application.external.RoleExternalService;
import com.xalispain.onboarding.application.external.UtilisateurExternalService;
import com.xalispain.onboarding.domain.exception.OnboardingNotFoundException;
import com.xalispain.onboarding.domain.model.Onboarding;
import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.onboarding.domain.model.RoleOnboardingCode;
import com.xalispain.onboarding.infrastructure.persistence.OnboardingRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class OnboardingService {

    private static final String ROLE_GERANT = RoleOnboardingCode.GERANT.name();

    private final OnboardingRepository onboardings;
    private final CommonService commonService;
    private final RoleExternalService roleExternalService;
    private final BoulangerieExternalService boulangerieExternalService;
    private final UtilisateurExternalService utilisateurExternalService;
    private final PlanAbonnementExternalService planAbonnementExternalService;
    private final AbonnementExternalService abonnementExternalService;
    private final Clock clock;

    public OnboardingService(
        OnboardingRepository onboardings,
        CommonService commonService,
        RoleExternalService roleExternalService,
        BoulangerieExternalService boulangerieExternalService,
        UtilisateurExternalService utilisateurExternalService,
        PlanAbonnementExternalService planAbonnementExternalService,
        AbonnementExternalService abonnementExternalService,
        Clock clock
    ) {
        this.onboardings = onboardings;
        this.commonService = commonService;
        this.roleExternalService = roleExternalService;
        this.boulangerieExternalService = boulangerieExternalService;
        this.utilisateurExternalService = utilisateurExternalService;
        this.planAbonnementExternalService = planAbonnementExternalService;
        this.abonnementExternalService = abonnementExternalService;
        this.clock = clock;
    }

    public OnboardingResponse creer(UUID utilisateurUuid) {
        return onboardings.findByUtilisateurUuid(utilisateurUuid)
            .map(this::toResponse)
            .orElseGet(() -> {
                Instant now = Instant.now(clock);

                Onboarding onboarding = new Onboarding();
                onboarding.setUtilisateurUuid(utilisateurUuid);
                onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
                onboarding.setCurrentStep(OnboardingStepCode.CHOIX_ROLE);
                onboarding.setStartedAt(now);
                onboarding.setLastActivityAt(now);

                return toResponse(onboardings.saveAndFlush(onboarding));
            });
    }

    public OnboardingResponse rechercherParUtilisateur(UUID utilisateurUuid) {
        return toResponse(trouverParUtilisateur(utilisateurUuid));
    }

    @Transactional
    public OnboardingResponse mettreAJourEtape(UUID utilisateurUuid, OnboardingStepCode stepCode) {
        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        if (onboarding.getOnboardingStatus() == OnboardingStatus.TERMINE) {
            return toResponse(onboarding);
        }

        if (onboarding.getOnboardingStatus() == OnboardingStatus.ABANDONNE) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Cet onboarding a été abandonné."
            );
        }

        onboarding.setCurrentStep(stepCode);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse terminer(UUID utilisateurUuid, UUID boulangerieUuid) {
        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        Instant now = Instant.now(clock);

        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setOnboardingStatus(OnboardingStatus.TERMINE);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        onboarding.setCompletedAt(now);
        onboarding.setLastActivityAt(now);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse enregistrerErreur(
        UUID utilisateurUuid,
        OnboardingStepCode stepCode,
        String errorCode,
        String errorMessage
    ) {
        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        onboarding.setCurrentStep(stepCode);
        onboarding.setOnboardingStatus(OnboardingStatus.ERREUR);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setErrorCode(errorCode);
        onboarding.setErrorMessage(errorMessage);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse abandonner(UUID utilisateurUuid) {
        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        onboarding.setOnboardingStatus(OnboardingStatus.ABANDONNE);
        onboarding.setLastActivityAt(Instant.now(clock));

        return toResponse(onboarding);
    }

    public OnboardingResponse rechercherPourUtilisateurConnecte() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();
        return rechercherParUtilisateur(utilisateurUuid);
    }

    @Transactional
    public OnboardingResponse choisirRole(OnboardingRoleRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);

        RoleExternalService.RoleOnboardingInfo role = roleExternalService.rechercherRoleDisponible(request.roleUuid());

        if (role == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Le rôle sélectionné n'est pas disponible pour l'onboarding."
            );
        }

        if (!isRoleOnboardingAutorise(role.code())) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le rôle sélectionné n'est pas autorisé pour l'onboarding."
            );
        }

        onboarding.setRoleUuid(role.uuid());
        onboarding.setCurrentStep(OnboardingStepCode.INFORMATIONS_BOULANGERIE);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse renseignerBoulangerie(OnboardingBoulangerieRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();
        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);
        verifierOnboardingModifiable(onboarding);
        if (onboarding.getRoleUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le profil professionnel doit être sélectionné avant les informations de la boulangerie."
            );
        }

        RoleExternalService.RoleOnboardingInfo role = roleExternalService.rechercherRoleDisponible(
            onboarding.getRoleUuid()
        );

        if (role == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Le rôle sélectionné est introuvable."
            );
        }

        onboarding.setNomBoulangerie(normaliserNullable(request.nom()));
        onboarding.setTelephoneBoulangerie(normaliserNullable(request.telephone()));
        onboarding.setEmailBoulangerie(normaliserNullable(request.email()));
        onboarding.setAdresseBoulangerie(normaliserNullable(request.adresse()));

        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_PLAN);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse choisirPlan(OnboardingPlanRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);

        if (onboarding.getRoleUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le profil professionnel doit être sélectionné avant la formule d'abonnement."
            );
        }

        if (isBlank(onboarding.getNomBoulangerie()) || isBlank(onboarding.getTelephoneBoulangerie())) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Les informations de la boulangerie doivent être renseignées avant la formule d'abonnement."
            );
        }

        PlanAbonnementExternalService.PlanOnboardingInfo plan = planAbonnementExternalService.rechercherPlanDisponible(
            request.planUuid()
        );

        if (plan == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "La formule sélectionnée n'est pas disponible."
            );
        }

        onboarding.setPlanUuid(plan.uuid());
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    public OnboardingRecapitulatifResponse rechercherRecapitulatif() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourRecapitulatif(onboarding);

        RoleExternalService.RoleOnboardingInfo role = roleExternalService.rechercherRoleDisponible(
            onboarding.getRoleUuid()
        );

        if (role == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Le rôle sélectionné est introuvable."
            );
        }

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
            planAbonnementExternalService.rechercherPlanDisponible(
                onboarding.getPlanUuid()
            );

        if (plan == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "La formule sélectionnée est introuvable."
            );
        }

        List<OnboardingRecapitulatifFonctionnaliteResponse> fonctionnalites =
            planAbonnementExternalService
                .rechercherFonctionnalites(plan.uuid())
                .stream()
                .map(fonctionnalite ->
                    new OnboardingRecapitulatifFonctionnaliteResponse(
                        fonctionnalite.uuid(),
                        fonctionnalite.code(),
                        fonctionnalite.nom(),
                        fonctionnalite.description()
                    )
                )
                .toList();

        return new OnboardingRecapitulatifResponse(
            role.uuid(),
            role.code(),
            role.libelle(),
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie(),
            onboarding.getEmailBoulangerie(),
            onboarding.getAdresseBoulangerie(),
            plan.uuid(),
            plan.code(),
            plan.nom(),
            plan.prixMensuel(),
            plan.nombreUtilisateursMax(),
            fonctionnalites
        );
    }

    @Transactional
    public OnboardingResponse finaliserOnboarding() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourFinalisation(onboarding);

        RoleExternalService.RoleOnboardingInfo role =
            roleExternalService.rechercherRoleDisponible(
                onboarding.getRoleUuid()
            );

        if (role == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Le rôle sélectionné est introuvable."
            );
        }

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
            planAbonnementExternalService.rechercherPlanDisponible(
                onboarding.getPlanUuid()
            );

        if (plan == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "La formule sélectionnée est introuvable."
            );
        }

        String typeBoulangerie = determinerTypeBoulangerie(role.code());

        UUID boulangerieUuid = onboarding.getBoulangerieUuid();

        if (boulangerieUuid == null) {
            BoulangerieExternalService.BoulangerieOnboardingInfo boulangerie =
                boulangerieExternalService.creer(
                    onboarding.getNomBoulangerie(),
                    onboarding.getTelephoneBoulangerie(),
                    onboarding.getEmailBoulangerie(),
                    onboarding.getAdresseBoulangerie(),
                    typeBoulangerie
                );

            boulangerieUuid = boulangerie.uuid();
            onboarding.setBoulangerieUuid(boulangerieUuid);
        }

        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            utilisateurExternalService.rattacherBoulangerie(
                utilisateurUuid,
                boulangerieUuid
            );

            utilisateurExternalService.affecterRole(
                utilisateurUuid,
                role.uuid()
            );

            abonnementExternalService.creerEssai(
                boulangerieUuid,
                plan.uuid(),
                LocalDate.now(clock)
            );
        } finally {
            BoulangerieContext.clear();
        }

        Instant now = Instant.now(clock);

        onboarding.setOnboardingStatus(OnboardingStatus.TERMINE);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        onboarding.setCompletedAt(now);
        onboarding.setLastActivityAt(now);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    private void verifierOnboardingModifiable(Onboarding onboarding) {
        if (onboarding.getOnboardingStatus() == OnboardingStatus.TERMINE) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "L'onboarding est déjà terminé."
            );
        }

        if (onboarding.getOnboardingStatus() == OnboardingStatus.ABANDONNE) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Cet onboarding a été abandonné."
            );
        }
    }

    private void verifierDonneesCompletesPourRecapitulatif(
        Onboarding onboarding
    ) {
        if (onboarding.getRoleUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le profil professionnel n'a pas été sélectionné."
            );
        }

        if (isBlank(onboarding.getNomBoulangerie())) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le nom de la boulangerie est obligatoire."
            );
        }

        if (isBlank(onboarding.getTelephoneBoulangerie())) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le téléphone professionnel est obligatoire."
            );
        }

        if (onboarding.getPlanUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "La formule n'a pas été sélectionnée."
            );
        }
    }

    private void verifierDonneesCompletesPourFinalisation(
        Onboarding onboarding
    ) {
        verifierDonneesCompletesPourRecapitulatif(onboarding);
    }

    private boolean isRoleOnboardingAutorise(String roleCode) {
        return ROLE_GERANT.equals(roleCode);
    }

    private String determinerTypeBoulangerie(String roleCode) {
        if (ROLE_GERANT.equals(roleCode)) {
            return ROLE_GERANT;
        }

        throw new BusinessException(
            ErrorCode.BUSINESS_ERROR,
            "Le profil professionnel sélectionné ne permet pas de créer une boulangerie."
        );
    }

    private Onboarding trouverParUtilisateur(UUID utilisateurUuid) {
        return onboardings.findByUtilisateurUuid(utilisateurUuid)
            .orElseThrow(() -> new OnboardingNotFoundException(utilisateurUuid));
    }

    private OnboardingResponse toResponse(Onboarding onboarding) {
        return new OnboardingResponse(
            onboarding.getUuid(),
            onboarding.getUtilisateurUuid(),
            onboarding.getBoulangerieUuid(),
            onboarding.getRoleUuid(),
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie(),
            onboarding.getEmailBoulangerie(),
            onboarding.getAdresseBoulangerie(),
            onboarding.getPlanUuid(),
            onboarding.getOnboardingStatus(),
            onboarding.getCurrentStep(),
            onboarding.getStartedAt(),
            onboarding.getCompletedAt(),
            onboarding.getLastActivityAt(),
            onboarding.getErrorCode(),
            onboarding.getErrorMessage()
        );
    }

    private String normaliserNullable(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        return normalized.isBlank() ? null : normalized;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
