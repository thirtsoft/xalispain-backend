package com.xalispain.onboarding.application.service;

import com.xalispain.caisse.application.external.CaisseRestService;
import com.xalispain.caisse.application.external.OnboardingMoyenPaiementCommand;
import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingProduitsCaisseRequest;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifFonctionnaliteResponse;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifResponse;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.dto.OnboardingStockInitialRequest;
import com.xalispain.onboarding.application.external.BoulangerieExternalService;
import com.xalispain.onboarding.application.external.MemberBoulangerExternalService;
import com.xalispain.onboarding.domain.exception.OnboardingNotFoundException;
import com.xalispain.onboarding.domain.model.Onboarding;
import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.onboarding.infrastructure.persistence.OnboardingRepository;
import com.xalispain.production.application.external.ProductionOnboardingCommand;
import com.xalispain.production.application.external.ProductionRestService;
import com.xalispain.produit.application.external.ProduitOnboardingCommand;
import com.xalispain.produit.application.external.ProduitRestService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.tenant.BoulangerieContext;
import com.xalispain.shared.utilis.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OnboardingService {

    private final OnboardingRepository onboardingRepository;
    private final CommonService commonService;
    private final BoulangerieExternalService boulangerieExternalService;
    private final MemberBoulangerExternalService memberBoulangerExternalService;
    private final ProduitRestService produitRestService;
    private final ProductionRestService productionRestService;
    private final CaisseRestService caisseRestService;
    private final Clock clock;

    public OnboardingService(
        OnboardingRepository onboardingRepository,
        CommonService commonService,
        BoulangerieExternalService boulangerieExternalService,
        MemberBoulangerExternalService memberBoulangerExternalService,
        ProduitRestService produitRestService,
        ProductionRestService productionRestService,
        CaisseRestService caisseRestService,
        Clock clock
    ) {
        this.onboardingRepository = onboardingRepository;
        this.commonService = commonService;
        this.boulangerieExternalService = boulangerieExternalService;
        this.memberBoulangerExternalService = memberBoulangerExternalService;
        this.caisseRestService = caisseRestService;
        this.produitRestService = produitRestService;
        this.productionRestService = productionRestService;
        this.clock = clock;
    }

    @Transactional
    public OnboardingResponse creer(UUID utilisateurUuid) {
        return onboardingRepository.findByUtilisateurUuid(utilisateurUuid)
            .map(this::toResponse)
            .orElseGet(() -> {
                Instant now = Instant.now(clock);

                Onboarding onboarding = new Onboarding();
                onboarding.setUtilisateurUuid(utilisateurUuid);
                onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
                onboarding.setCurrentStep(OnboardingStepCode.INITIALISATION_ONBOARDING);
                onboarding.setStartedAt(now);
                onboarding.setLastActivityAt(now);

                return toResponse(onboardingRepository.save(onboarding));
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
    public OnboardingResponse renseignerBoulangerie(OnboardingBoulangerieRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);

        String nom = StringUtils.normaliserNullable(request.nom());
        String telephone = StringUtils.normaliserNullable(request.telephone());
        String adresse = StringUtils.normaliserNullable(request.adresse());
        String modeVente = StringUtils.normaliserNullable(request.modeVente());

        verifierInformationsBoulangerie(nom, telephone, modeVente);

        UUID boulangerieUuid = onboarding.getBoulangerieUuid();

        if (boulangerieUuid == null) {

            try {
                BoulangerieContext.clear();

                BoulangerieExternalService.BoulangerieOnboardingInfo boulangerie =
                    boulangerieExternalService.creerPourOnboarding(
                        utilisateurUuid, nom, telephone, adresse, modeVente
                    );

                boulangerieUuid = boulangerie.uuid();

                BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

//                RoleExternalService.RoleOnboardingInfo role = roleExternalService
//                    .creerRoleProprietaire(boulangerieUuid);

                memberBoulangerExternalService.creerMembreBoulangerie(
                    utilisateurUuid, boulangerieUuid, null
                );

            } finally {
                BoulangerieContext.clear();
            }

            onboarding.setBoulangerieUuid(boulangerieUuid);

        } else {

            try {
                BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

                boulangerieExternalService.modifierPourOnboarding(
                    boulangerieUuid,
                    nom, telephone, adresse, modeVente
                );

            } finally {
                BoulangerieContext.clear();
            }
        }

        onboarding.setBoulangerieUuid(boulangerieUuid);
        onboarding.setNomBoulangerie(nom);
        onboarding.setTelephoneBoulangerie(telephone);
        onboarding.setAdresseBoulangerie(adresse);

        onboarding.setCurrentStep(OnboardingStepCode.INFORMATIONS_BOULANGERIE);
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingResponse renseignerProduitsEtCaisse(OnboardingProduitsCaisseRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);

        verifierInformationsBoulangerieSeule(
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie()
        );

        if (request.produits() == null || request.produits().isEmpty()) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Au moins un produit doit être sélectionné."
            );
        }

        if (request.moyensPaiement() == null
            || request.moyensPaiement().isEmpty()) {

            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Au moins un moyen de paiement doit être sélectionné."
            );
        }

        UUID boulangerieUuid = onboarding.getBoulangerieUuid();

        List<ProduitOnboardingCommand> produits = request.produits()
            .stream()
            .map(produit -> new ProduitOnboardingCommand(
                produit.code(),
                produit.nom(),
                produit.prix(),
                produit.unite(),
                produit.categorieProduitCode()
            ))
            .toList();

        List<ProduitRestService.ProduitOnboardingInfo> produitsEnregistres =
            produitRestService.enregistrerDepuisOnboarding(boulangerieUuid, produits);

        List<ProductionOnboardingCommand> productions = request.produits()
            .stream()
            .map(produit -> {

                ProduitRestService.ProduitOnboardingInfo produitEnregistre =
                    produitsEnregistres.stream()
                        .filter(info ->
                            info.code().equals(StringUtils.normaliserChamps(produit.code())))
                        .findFirst()
                        .orElseThrow(() ->
                            new BusinessException(
                                ErrorCode.RESOURCE_NOT_FOUND,
                                "Produit introuvable après son enregistrement : "
                                    + produit.code()
                            )
                        );

                return new ProductionOnboardingCommand(
                    produitEnregistre.uuid(),
                    produit.productionJournaliereEstimee()
                );
            })
            .toList();

        productionRestService.enregistrerDepuisOnboarding(boulangerieUuid, utilisateurUuid, productions);

        List<OnboardingMoyenPaiementCommand> moyensPaiement = request.moyensPaiement()
            .stream()
            .map(moyenPaiement ->
                new OnboardingMoyenPaiementCommand(moyenPaiement.code()))
            .toList();

        caisseRestService.configurerDepuisOnboarding(boulangerieUuid, moyensPaiement);

        onboarding.setCurrentStep(OnboardingStepCode.PRODUITS_ET_CAISSE);

        preparerPourModification(onboarding);

        return toResponse(onboarding);
    }


    @Transactional
    public OnboardingResponse renseignerStockInitial(OnboardingStockInitialRequest request) {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierInformationsBoulangerieSeule(
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie()
        );

//        if (request.articles() == null) {
//            throw new BusinessException(
//                ErrorCode.BUSINESS_ERROR,
//                "Les articles de stock sont obligatoires."
//            );
//        }

        /*
         * Le stock initial est optionnel fonctionnellement.
         *
         * Si aucun article n'est renseigné, l'étape reste valide.
         * Les articles renseignés seront transmis au module Stock
         * lorsque sa façade d'application sera branchée.
         */

        onboarding.setCurrentStep(OnboardingStepCode.STOCK_INITIAL);

        preparerPourModification(onboarding);

        return toResponse(onboarding);
    }

    public OnboardingRecapitulatifResponse rechercherRecapitulatif() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourRecapitulatif(onboarding);

        List<OnboardingRecapitulatifFonctionnaliteResponse> fonctionnalites =
            List.of();

        return new OnboardingRecapitulatifResponse(
            null,
            null,
            null,
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie(),
            onboarding.getAdresseBoulangerie(),
            null,

            //    onboarding.getModeVente(),
            fonctionnalites
        );
    }

    /**
     * Finalisation de l'onboarding.
     * <p>
     * 1. Création de la boulangerie
     * 2. Création automatique du rôle PROPRIETAIRE
     * 3. Création du membre de la boulangerie
     * 4. Finalisation de l'onboarding
     */
    @Transactional
    public OnboardingResponse finaliserOnboarding() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourFinalisation(onboarding);

        UUID boulangerieUuid = onboarding.getBoulangerieUuid();

        if (boulangerieUuid == null) {

            BoulangerieExternalService.BoulangerieOnboardingInfo boulangerie =
                boulangerieExternalService.creerPourOnboarding(
                    commonService.getCurrentUserUuid(),
                    onboarding.getNomBoulangerie(),
                    onboarding.getTelephoneBoulangerie(),
                    onboarding.getAdresseBoulangerie(),
                    null
                    // onboarding.getModeVente()
                );

            boulangerieUuid = boulangerie.uuid();

            onboarding.setBoulangerieUuid(boulangerieUuid);
        }

        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            /*
             * Le propriétaire est créé automatiquement.
             *
             * Le rôle n'est donc plus sélectionné dans l'onboarding.
             */
//            RoleExternalService.RoleOnboardingInfo role =
//                roleExternalService.creerRoleProprietaire(
//                    boulangerieUuid
//                );

//            utilisateurExternalService.creerMembreBoulangerie(
//                utilisateurUuid,
//                boulangerieUuid,
//                role.uuid()
//            );

        } finally {
            BoulangerieContext.clear();
        }

        Instant now = Instant.now(clock);

        onboarding.setOnboardingStatus(
            OnboardingStatus.TERMINE
        );

        onboarding.setCurrentStep(
            OnboardingStepCode.VALIDATION
        );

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

    private void verifierInformationsBoulangerie(String nom, String telephone, String modeVente) {
        if (StringUtils.isBlank(nom)) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le nom de la boulangerie est obligatoire."
            );
        }

        if (StringUtils.isBlank(telephone)) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le téléphone professionnel est obligatoire."
            );
        }

        if (StringUtils.isBlank(modeVente)) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le mode de vente est obligatoire."
            );
        }
    }

    private void verifierInformationsBoulangerieSeule(String nom, String telephone) {
        if (StringUtils.isBlank(nom)) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le nom de la boulangerie est obligatoire."
            );
        }

        if (StringUtils.isBlank(telephone)) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Le téléphone professionnel est obligatoire."
            );
        }
    }


    private void verifierDonneesCompletesPourRecapitulatif(
        Onboarding onboarding
    ) {
        verifierInformationsBoulangerieSeule(
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie()
        );
    }

    private void verifierDonneesCompletesPourFinalisation(
        Onboarding onboarding
    ) {
        verifierInformationsBoulangerieSeule(
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie()
        );

        if (onboarding.getCurrentStep()
            != OnboardingStepCode.VALIDATION) {

            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Les étapes de l'onboarding doivent être terminées avant la finalisation."
            );
        }
    }

    private void preparerPourModification(
        Onboarding onboarding
    ) {
        onboarding.setOnboardingStatus(
            OnboardingStatus.EN_COURS
        );

        onboarding.setLastActivityAt(
            Instant.now(clock)
        );

        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);
    }

    private Onboarding trouverParUtilisateur(UUID utilisateurUuid) {
        return onboardingRepository.findByUtilisateurUuid(utilisateurUuid)
            .orElseThrow(
                () -> new OnboardingNotFoundException(utilisateurUuid)
            );
    }

    public OnboardingResponse rechercherParUtilisateurOuNull(UUID utilisateurUuid) {
        return onboardingRepository.findByUtilisateurUuid(utilisateurUuid)
            .map(this::toResponse)
            .orElse(null);
    }

    private OnboardingResponse toResponse(Onboarding onboarding) {
        return new OnboardingResponse(
            onboarding.getUuid(),
            onboarding.getUtilisateurUuid(),
            onboarding.getBoulangerieUuid(),
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie(),
            onboarding.getAdresseBoulangerie(),
            onboarding.getOnboardingStatus(),
            onboarding.getCurrentStep(),
            onboarding.getStartedAt(),
            onboarding.getCompletedAt(),
            onboarding.getLastActivityAt(),
            onboarding.getErrorCode(),
            onboarding.getErrorMessage()
        );
    }
}
