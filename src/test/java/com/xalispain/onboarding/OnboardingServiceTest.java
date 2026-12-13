package com.xalispain.onboarding;

import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingPlanRequest;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.dto.OnboardingRoleRequest;
import com.xalispain.onboarding.application.external.AbonnementExternalService;
import com.xalispain.onboarding.application.external.BoulangerieExternalService;
import com.xalispain.onboarding.application.external.PlanAbonnementExternalService;
import com.xalispain.onboarding.application.external.RoleExternalService;
import com.xalispain.onboarding.application.external.UtilisateurExternalService;
import com.xalispain.onboarding.application.service.OnboardingService;
import com.xalispain.onboarding.domain.model.Onboarding;
import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.onboarding.infrastructure.persistence.OnboardingRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OnboardingServiceTest {

    private static final Instant NOW =
        Instant.parse("2026-12-09T00:00:00Z");

    @Mock
    private OnboardingRepository onboardings;

    @Mock
    private CommonService commonService;

    @Mock
    private RoleExternalService roleExternalService;

    @Mock
    private BoulangerieExternalService boulangerieExternalService;

    @Mock
    private UtilisateurExternalService utilisateurExternalService;

    @Mock
    private PlanAbonnementExternalService planAbonnementExternalService;

    @Mock
    private AbonnementExternalService abonnementExternalService;

    @Mock
    private Clock clock;

    @InjectMocks
    private OnboardingService service;

    private UUID utilisateurUuid;
    private UUID roleUuid;
    private UUID planUuid;
    private UUID boulangerieUuid;

    @BeforeEach
    void setUp() {
        utilisateurUuid = UUID.randomUUID();
        roleUuid = UUID.randomUUID();
        planUuid = UUID.randomUUID();
        boulangerieUuid = UUID.randomUUID();

        BoulangerieContext.clear();
    }

    @AfterEach
    void tearDown() {
        BoulangerieContext.clear();
    }

    @Test
    void doitCreerUnOnboardingLorsquIlNExistePas() {
        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.empty());

        Onboarding onboarding = new Onboarding();
        onboarding.setUtilisateurUuid(utilisateurUuid);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_ROLE);

        when(onboardings.saveAndFlush(any(Onboarding.class)))
            .thenReturn(onboarding);

        OnboardingResponse response = service.creer(utilisateurUuid);

        assertNotNull(response);
        assertEquals(utilisateurUuid, response.utilisateurUuid());
        assertEquals(OnboardingStatus.EN_COURS, response.onboardingStatus());
        assertEquals(OnboardingStepCode.CHOIX_ROLE, response.currentStep());

        verify(onboardings).saveAndFlush(any(Onboarding.class));
    }

    @Test
    void neDoitPasCreerUnDeuxiemeOnboarding() {
        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingResponse response = service.creer(utilisateurUuid);

        assertNotNull(response);
        assertEquals(utilisateurUuid, response.utilisateurUuid());

        verify(onboardings, never())
            .saveAndFlush(any(Onboarding.class));
    }

    @Test
    void doitPermettreDeModifierLeRoleApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_PLAN);
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setPlanUuid(planUuid);

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        OnboardingResponse response =
            service.choisirRole(new OnboardingRoleRequest(roleUuid));

        assertEquals(roleUuid, response.roleUuid());
        assertEquals("Cabinet Pedia", response.nomBoulangerie());
        assertEquals("770000000", response.telephoneBoulangerie());
        assertEquals(planUuid, response.planUuid());
        assertEquals(
            OnboardingStepCode.INFORMATIONS_BOULANGERIE,
            response.currentStep()
        );
        assertEquals(
            OnboardingStatus.EN_COURS,
            response.onboardingStatus()
        );
    }

    @Test
    void doitPermettreDeModifierLesInformationsBoulangerieApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        onboarding.setPlanUuid(planUuid);

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        OnboardingBoulangerieRequest request =
            new OnboardingBoulangerieRequest(
                "Nouveau Cabinet",
                "771234567",
                "contact@cabinet.sn",
                "Dakar"
            );

        OnboardingResponse response =
            service.renseignerBoulangerie(request);

        assertEquals(
            "Nouveau Cabinet",
            response.nomBoulangerie()
        );
        assertEquals(
            "771234567",
            response.telephoneBoulangerie()
        );
        assertEquals(
            "contact@cabinet.sn",
            response.emailBoulangerie()
        );
        assertEquals(
            "Dakar",
            response.adresseBoulangerie()
        );
        assertEquals(planUuid, response.planUuid());
        assertEquals(
            OnboardingStepCode.CHOIX_PLAN,
            response.currentStep()
        );
    }

    @Test
    void doitPermettreDeModifierLePlanApresRetourEnArriere() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        UUID nouveauPlanUuid = UUID.randomUUID();

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
            new PlanAbonnementExternalService.PlanOnboardingInfo(
                nouveauPlanUuid,
                "ESSENTIEL",
                "Essentiel",
                new BigDecimal(10000),
                1
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(planAbonnementExternalService.rechercherPlanDisponible(
            nouveauPlanUuid
        )).thenReturn(plan);

        OnboardingResponse response =
            service.choisirPlan(
                new OnboardingPlanRequest(nouveauPlanUuid)
            );

        assertEquals(nouveauPlanUuid, response.planUuid());
        assertEquals(
            OnboardingStepCode.VALIDATION,
            response.currentStep()
        );
        assertEquals(
            OnboardingStatus.EN_COURS,
            response.onboardingStatus()
        );
    }

    @Test
    void doitConserverLesDonneesExistantesLorsDuChangementDeRole() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(UUID.randomUUID());
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setEmailBoulangerie("contact@cabinet.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Administrateur cabinet"
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        OnboardingResponse response =
            service.choisirRole(new OnboardingRoleRequest(roleUuid));

        assertEquals(roleUuid, response.roleUuid());
        assertEquals(
            "Cabinet Pedia",
            response.nomBoulangerie()
        );
        assertEquals(
            "770000000",
            response.telephoneBoulangerie()
        );
        assertEquals(
            "contact@cabinet.sn",
            response.emailBoulangerie()
        );
        assertEquals(
            "Dakar",
            response.adresseBoulangerie()
        );
        assertEquals(planUuid, response.planUuid());
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingTermine() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setOnboardingStatus(OnboardingStatus.TERMINE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        assertThrows(
            BusinessException.class,
            () -> service.choisirRole(
                new OnboardingRoleRequest(roleUuid)
            )
        );

        verify(roleExternalService, never())
            .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingAbandonne() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setOnboardingStatus(OnboardingStatus.ABANDONNE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        assertThrows(
            BusinessException.class,
            () -> service.choisirRole(
                new OnboardingRoleRequest(roleUuid)
            )
        );

        verify(roleExternalService, never())
            .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLeChoixDUnRoleNonDisponible() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(null);

        assertThrows(
            BusinessException.class,
            () -> service.choisirRole(
                new OnboardingRoleRequest(roleUuid)
            )
        );
    }

    @Test
    void doitRefuserUnRoleNonAutorise() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "BOULANGER",
                "Boulanger"
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        assertThrows(
            BusinessException.class,
            () -> service.choisirRole(
                new OnboardingRoleRequest(roleUuid)
            )
        );
    }

    @Test
    void doitRefuserLesInformationsBoulangerieSansRole() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingBoulangerieRequest request =
            new OnboardingBoulangerieRequest(
                "Cabinet Pedia",
                "770000000",
                "contact@cabinet.sn",
                "Dakar"
            );

        assertThrows(
            BusinessException.class,
            () -> service.renseignerBoulangerie(request)
        );

        verify(roleExternalService, never())
            .rechercherRoleDisponible(any(UUID.class));
    }

    @Test
    void doitRefuserLePlanSansInformationsBoulangerieCompletes() {
        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie(null);
        onboarding.setTelephoneBoulangerie("770000000");

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        assertThrows(
            BusinessException.class,
            () -> service.choisirPlan(
                new OnboardingPlanRequest(planUuid)
            )
        );

        verify(planAbonnementExternalService, never())
            .rechercherPlanDisponible(any(UUID.class));
    }

    @Test
    void doitFinaliserOnboardingEtCreerBoulangerie() {
        when(clock.instant()).thenReturn(NOW);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setEmailBoulangerie("contact@cabinet.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
            new PlanAbonnementExternalService.PlanOnboardingInfo(
                planUuid,
                "ESSENTIEL",
                "Essentiel",
                new BigDecimal(10000),
                1
            );

        BoulangerieExternalService.BoulangerieOnboardingInfo boulangerie =
            new BoulangerieExternalService.BoulangerieOnboardingInfo(
                boulangerieUuid,
                "Cabinet Pedia",
                null,
                null
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        when(planAbonnementExternalService.rechercherPlanDisponible(planUuid))
            .thenReturn(plan);

        when(boulangerieExternalService.creer(
            eq("Cabinet Pedia"),
            eq("770000000"),
            eq("contact@cabinet.sn"),
            eq("Dakar"),
            eq("GERANT")
        )).thenReturn(boulangerie);

        OnboardingResponse response = service.finaliserOnboarding();

        assertEquals(
            boulangerieUuid,
            response.boulangerieUuid()
        );
        assertEquals(
            OnboardingStatus.TERMINE,
            response.onboardingStatus()
        );
        assertEquals(
            OnboardingStepCode.VALIDATION,
            response.currentStep()
        );
        assertNotNull(response.completedAt());
        assertEquals(NOW, response.completedAt());
        assertEquals(NOW, response.lastActivityAt());

        verify(boulangerieExternalService).creer(
            eq("Cabinet Pedia"),
            eq("770000000"),
            eq("contact@cabinet.sn"),
            eq("Dakar"),
            eq("GERANT")
        );

        verify(utilisateurExternalService)
            .rattacherBoulangerie(
                utilisateurUuid,
                boulangerieUuid
            );

        verify(utilisateurExternalService)
            .affecterRole(
                utilisateurUuid,
                roleUuid
            );

        verify(abonnementExternalService)
            .creerEssai(
                eq(boulangerieUuid),
                eq(planUuid),
                eq(LocalDate.of(2026, 12, 9))
            );
    }

    @Test
    void neDoitPasRecreerBoulangerieSiElleExisteDeja() {
        when(clock.instant()).thenReturn(NOW);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding = creerOnboarding();
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setEmailBoulangerie("contact@cabinet.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        PlanAbonnementExternalService.PlanOnboardingInfo plan =
            new PlanAbonnementExternalService.PlanOnboardingInfo(
                planUuid,
                "ESSENTIEL",
                "Essentiel",
                new BigDecimal(10000),
                1
            );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        when(planAbonnementExternalService.rechercherPlanDisponible(planUuid))
            .thenReturn(plan);

        OnboardingResponse response =
            service.finaliserOnboarding();

        assertEquals(
            boulangerieUuid,
            response.boulangerieUuid()
        );
        assertEquals(
            OnboardingStatus.TERMINE,
            response.onboardingStatus()
        );
        assertEquals(
            OnboardingStepCode.VALIDATION,
            response.currentStep()
        );
        assertEquals(NOW, response.completedAt());
        assertEquals(NOW, response.lastActivityAt());

        verify(boulangerieExternalService, never())
            .creer(any(), any(), any(), any(), any());

        verify(utilisateurExternalService)
            .rattacherBoulangerie(
                utilisateurUuid,
                boulangerieUuid
            );

        verify(utilisateurExternalService)
            .affecterRole(
                utilisateurUuid,
                roleUuid
            );

        verify(abonnementExternalService)
            .creerEssai(
                eq(boulangerieUuid),
                eq(planUuid),
                eq(LocalDate.of(2026, 12, 9))
            );
    }

    @Test
    void doitRetournerLesDonneesPersistesDansLaReponse() {
        Onboarding onboarding = creerOnboarding();

        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Cabinet Pedia");
        onboarding.setTelephoneBoulangerie("770000000");
        onboarding.setEmailBoulangerie("contact@cabinet.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setPlanUuid(planUuid);
        onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingResponse response =
            service.rechercherParUtilisateur(utilisateurUuid);

        assertEquals(
            utilisateurUuid,
            response.utilisateurUuid()
        );
        assertEquals(
            boulangerieUuid,
            response.boulangerieUuid()
        );
        assertEquals(
            roleUuid,
            response.roleUuid()
        );
        assertEquals(
            "Cabinet Pedia",
            response.nomBoulangerie()
        );
        assertEquals(
            "770000000",
            response.telephoneBoulangerie()
        );
        assertEquals(
            "contact@cabinet.sn",
            response.emailBoulangerie()
        );
        assertEquals(
            "Dakar",
            response.adresseBoulangerie()
        );
        assertEquals(
            planUuid,
            response.planUuid()
        );
        assertEquals(
            OnboardingStepCode.VALIDATION,
            response.currentStep()
        );
    }

    private Onboarding creerOnboarding() {
        Onboarding onboarding = new Onboarding();

        onboarding.setUtilisateurUuid(utilisateurUuid);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setCurrentStep(OnboardingStepCode.CHOIX_ROLE);
        onboarding.setStartedAt(NOW);
        onboarding.setLastActivityAt(NOW);

        return onboarding;
    }
}
