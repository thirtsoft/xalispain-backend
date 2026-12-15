package com.xalispain.onboarding;

import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.external.AbonnementExternalService;
import com.xalispain.onboarding.application.external.BoulangerieExternalService;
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

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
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
    private AbonnementExternalService abonnementExternalService;

    @Mock
    private Clock clock;

    @InjectMocks
    private OnboardingService service;

    private UUID utilisateurUuid;
    private UUID roleUuid;
    private UUID boulangerieUuid;

    @BeforeEach
    void setUp() {
        utilisateurUuid = UUID.randomUUID();
        roleUuid = UUID.randomUUID();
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

        when(clock.instant())
            .thenReturn(NOW);

        when(onboardings.save(any(Onboarding.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        OnboardingResponse response =
            service.creer(utilisateurUuid);

        assertThat(response).isNotNull();

        assertThat(response.utilisateurUuid())
            .isEqualTo(utilisateurUuid);

        assertThat(response.boulangerieUuid())
            .isNull();

        assertThat(response.roleUuid())
            .isNull();

        assertThat(response.onboardingStatus())
            .isEqualTo(OnboardingStatus.EN_COURS);

        assertThat(response.currentStep())
            .isEqualTo(OnboardingStepCode.CHOIX_ROLE);

        assertThat(response.startedAt())
            .isEqualTo(NOW);

        assertThat(response.lastActivityAt())
            .isEqualTo(NOW);

        verify(onboardings)
            .save(any(Onboarding.class));
    }

    @Test
    void neDoitPasCreerUnDeuxiemeOnboarding() {

        Onboarding onboarding =
            creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingResponse response =
            service.creer(utilisateurUuid);

        assertThat(response).isNotNull();

        assertThat(response.utilisateurUuid())
            .isEqualTo(utilisateurUuid);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitPermettreDeModifierLeRoleApresRetourEnArriere() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setCurrentStep(
            OnboardingStepCode.INFORMATIONS_BOULANGERIE
        );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        OnboardingResponse response =
            service.choisirRole(roleUuid);

        assertThat(response.roleUuid())
            .isEqualTo(roleUuid);

        assertThat(response.currentStep())
            .isEqualTo(
                OnboardingStepCode.INFORMATIONS_BOULANGERIE
            );

        assertThat(response.onboardingStatus())
            .isEqualTo(OnboardingStatus.EN_COURS);
    }

    @Test
    void doitPermettreDeModifierLesInformationsBoulangerieApresRetourEnArriere() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(roleUuid);
        onboarding.setCurrentStep(
            OnboardingStepCode.PRODUITS_ET_CAISSE
        );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingBoulangerieRequest request =
            new OnboardingBoulangerieRequest(
                "Xalispain Bakery",
                "771234567",
                "bakery@xalispain.sn",
                "Dakar"
            );

        OnboardingResponse response =
            service.renseignerBoulangerie(request);

        assertThat(response.nomBoulangerie())
            .isEqualTo("Xalispain Bakery");

        assertThat(response.telephoneBoulangerie())
            .isEqualTo("771234567");

        assertThat(response.emailBoulangerie())
            .isEqualTo("bakery@xalispain.sn");

        assertThat(response.adresseBoulangerie())
            .isEqualTo("Dakar");

        assertThat(response.currentStep())
            .isEqualTo(
                OnboardingStepCode.PRODUITS_ET_CAISSE
            );
    }

    @Test
    void doitConserverLesDonneesExistantesLorsDuChangementDeRole() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Ancienne Boulangerie");
        onboarding.setTelephoneBoulangerie("771111111");
        onboarding.setEmailBoulangerie("ancien@bakery.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setCurrentStep(
            OnboardingStepCode.INFORMATIONS_BOULANGERIE
        );

        UUID nouveauRoleUuid = UUID.randomUUID();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                nouveauRoleUuid,
                "GERANT",
                "Gérant"
            );

        when(roleExternalService.rechercherRoleDisponible(
            nouveauRoleUuid
        )).thenReturn(role);

        OnboardingResponse response =
            service.choisirRole(nouveauRoleUuid);

        assertThat(response.roleUuid())
            .isEqualTo(nouveauRoleUuid);

        assertThat(response.nomBoulangerie())
            .isEqualTo("Ancienne Boulangerie");

        assertThat(response.telephoneBoulangerie())
            .isEqualTo("771111111");

        assertThat(response.emailBoulangerie())
            .isEqualTo("ancien@bakery.sn");

        assertThat(response.adresseBoulangerie())
            .isEqualTo("Dakar");
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingTermine() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding(OnboardingStatus.TERMINE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        assertThatThrownBy(() ->
            service.choisirRole(roleUuid)
        ).isInstanceOf(BusinessException.class);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitRefuserLaModificationDUnOnboardingAbandonne() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding(OnboardingStatus.ABANDONNE);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        assertThatThrownBy(() ->
            service.choisirRole(roleUuid)
        ).isInstanceOf(BusinessException.class);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitRefuserLeChoixDUnRoleNonDisponible() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(null);

        assertThatThrownBy(() ->
            service.choisirRole(roleUuid)
        ).isInstanceOf(BusinessException.class);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitRefuserUnRoleNonAutorise() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "CAISSIER",
                "Caissier"
            );

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        assertThatThrownBy(() ->
            service.choisirRole(roleUuid)
        ).isInstanceOf(BusinessException.class);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitRefuserLesInformationsBoulangerieSansRole() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(null);

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        OnboardingBoulangerieRequest request =
            new OnboardingBoulangerieRequest(
                "Xalispain Bakery",
                "771234567",
                "bakery@xalispain.sn",
                "Dakar"
            );

        assertThatThrownBy(() ->
            service.renseignerBoulangerie(request)
        ).isInstanceOf(BusinessException.class);

        verify(onboardings, never())
            .save(any(Onboarding.class));
    }

    @Test
    void doitFinaliserOnboardingEtCreerBoulangerie() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        when(clock.instant())
            .thenReturn(NOW);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(roleUuid);
        onboarding.setNomBoulangerie("Xalispain Bakery");
        onboarding.setTelephoneBoulangerie("771234567");
        onboarding.setEmailBoulangerie("bakery@xalispain.sn");
        onboarding.setAdresseBoulangerie("Dakar");

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        BoulangerieExternalService.BoulangerieOnboardingInfo boulangerie =
            new BoulangerieExternalService.BoulangerieOnboardingInfo(
                boulangerieUuid,
                "BOULANGERIE-001",
                "Xalispain Bakery",
                "GERANT"
            );

        when(boulangerieExternalService.creer(
            "Xalispain Bakery",
            "771234567",
            "bakery@xalispain.sn",
            "Dakar",
            "GERANT"
        )).thenReturn(boulangerie);

        doNothing().when(utilisateurExternalService)
            .rattacherBoulangerie(
                utilisateurUuid,
                boulangerieUuid
            );

        doNothing().when(utilisateurExternalService)
            .affecterRole(
                utilisateurUuid,
                roleUuid
            );

        OnboardingResponse response =
            service.finaliserOnboarding();

        assertThat(response).isNotNull();

        assertThat(response.boulangerieUuid())
            .isEqualTo(boulangerieUuid);

        assertThat(response.onboardingStatus())
            .isEqualTo(OnboardingStatus.TERMINE);

        assertThat(response.currentStep())
            .isEqualTo(OnboardingStepCode.VALIDATION);

        assertThat(response.completedAt())
            .isEqualTo(NOW);

        verify(boulangerieExternalService)
            .creer(
                "Xalispain Bakery",
                "771234567",
                "bakery@xalispain.sn",
                "Dakar",
                "GERANT"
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
    }

    @Test
    void neDoitPasRecreerBoulangerieSiElleExisteDeja() {

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        when(clock.instant())
            .thenReturn(NOW);

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(roleUuid);
        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setNomBoulangerie("Xalispain Bakery");
        onboarding.setTelephoneBoulangerie("771234567");
        onboarding.setEmailBoulangerie("bakery@xalispain.sn");
        onboarding.setAdresseBoulangerie("Dakar");

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        RoleExternalService.RoleOnboardingInfo role =
            new RoleExternalService.RoleOnboardingInfo(
                roleUuid,
                "GERANT",
                "Gérant"
            );

        when(roleExternalService.rechercherRoleDisponible(roleUuid))
            .thenReturn(role);

        doNothing().when(utilisateurExternalService)
            .rattacherBoulangerie(
                utilisateurUuid,
                boulangerieUuid
            );

        doNothing().when(utilisateurExternalService)
            .affecterRole(
                utilisateurUuid,
                roleUuid
            );

        OnboardingResponse response =
            service.finaliserOnboarding();

        assertThat(response).isNotNull();

        assertThat(response.boulangerieUuid())
            .isEqualTo(boulangerieUuid);

        verify(boulangerieExternalService, never())
            .creer(
                any(),
                any(),
                any(),
                any(),
                any()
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
    }

    @Test
    void doitRetournerLesDonneesPersistesDansLaReponse() {

        Onboarding onboarding =
            creerOnboarding();

        onboarding.setRoleUuid(roleUuid);
        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setNomBoulangerie("Xalispain Bakery");
        onboarding.setTelephoneBoulangerie("771234567");
        onboarding.setEmailBoulangerie("bakery@xalispain.sn");
        onboarding.setAdresseBoulangerie("Dakar");
        onboarding.setCurrentStep(
            OnboardingStepCode.PRODUITS_ET_CAISSE
        );

        when(onboardings.findByUtilisateurUuid(utilisateurUuid))
            .thenReturn(Optional.of(onboarding));

        when(commonService.getCurrentUserUuid())
            .thenReturn(utilisateurUuid);

        OnboardingResponse response =
            service.rechercherPourUtilisateurConnecte();

        assertThat(response).isNotNull();

        assertThat(response.utilisateurUuid())
            .isEqualTo(utilisateurUuid);

        assertThat(response.boulangerieUuid())
            .isEqualTo(boulangerieUuid);

        assertThat(response.roleUuid())
            .isEqualTo(roleUuid);

        assertThat(response.nomBoulangerie())
            .isEqualTo("Xalispain Bakery");

        assertThat(response.telephoneBoulangerie())
            .isEqualTo("771234567");

        assertThat(response.emailBoulangerie())
            .isEqualTo("bakery@xalispain.sn");

        assertThat(response.adresseBoulangerie())
            .isEqualTo("Dakar");

        assertThat(response.onboardingStatus())
            .isEqualTo(OnboardingStatus.EN_COURS);

        assertThat(response.currentStep())
            .isEqualTo(
                OnboardingStepCode.PRODUITS_ET_CAISSE
            );

        assertThat(response.startedAt())
            .isEqualTo(NOW);

        assertThat(response.lastActivityAt())
            .isEqualTo(NOW);
    }

    private Onboarding creerOnboarding() {
        return creerOnboarding(OnboardingStatus.EN_COURS);
    }

    private Onboarding creerOnboarding(
        OnboardingStatus status
    ) {
        Onboarding onboarding = new Onboarding();

        onboarding.setUuid(UUID.randomUUID());
        onboarding.setUtilisateurUuid(utilisateurUuid);
        onboarding.setOnboardingStatus(status);
        onboarding.setCurrentStep(
            OnboardingStepCode.CHOIX_ROLE
        );
        onboarding.setStartedAt(NOW);
        onboarding.setLastActivityAt(NOW);

        return onboarding;
    }
}
