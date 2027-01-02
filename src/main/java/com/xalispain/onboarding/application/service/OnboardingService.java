package com.xalispain.onboarding.application.service;

import com.xalispain.boulangerie.application.external.BoulangerieExternalService;
import com.xalispain.boulangerie.application.external.dto.BoulangerieOnboardingInfo;
import com.xalispain.caisse.application.external.CaisseExternalService;
import com.xalispain.caisse.application.external.OnboardingMoyenPaiementCommand;
import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingProduitsCaisseRequest;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifFonctionnaliteResponse;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifResponse;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.dto.OnboardingStockInitialRequest;
import com.xalispain.onboarding.domain.exception.OnboardingNotFoundException;
import com.xalispain.onboarding.domain.model.Onboarding;
import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.onboarding.infrastructure.persistence.OnboardingRepository;
import com.xalispain.production.application.external.ProductionExternalService;
import com.xalispain.production.application.external.ProductionOnboardingCommand;
import com.xalispain.produit.application.external.ProduitExternalService;
import com.xalispain.produit.application.external.StockProduitExternalService;
import com.xalispain.produit.application.external.dto.OnboardingStockInitialIngredientCommand;
import com.xalispain.produit.application.external.dto.ProduitOnboardingCommand;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.tenant.BoulangerieContext;
import com.xalispain.shared.utilis.StringUtils;
import com.xalispain.utilisateur.application.external.MemberBoulangerExternalService;
import com.xalispain.utilisateur.application.external.RoleBoulangerieExternalService;
import com.xalispain.utilisateur.application.external.UtilisateurExternalService;
import com.xalispain.utilisateur.application.external.dto.OnboardingRoleBoulangerieInfo;
import com.xalispain.utilisateur.application.external.dto.UtilisateurExternalInfo;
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
    private final ProduitExternalService produitExternalService;
    private final ProductionExternalService productionExternalService;
    private final CaisseExternalService caisseExternalService;
    private final RoleBoulangerieExternalService roleBoulangerieExternalService;
    private final MemberBoulangerExternalService memberBoulangerExternalService;
    private final StockProduitExternalService stockProduitExternalService;
    private final UtilisateurExternalService utilisateurExternalService;

    private final Clock clock;

    public OnboardingService(
        OnboardingRepository onboardingRepository,
        CommonService commonService,
        BoulangerieExternalService boulangerieExternalService,
        ProduitExternalService produitExternalService,
        ProductionExternalService productionExternalService,
        CaisseExternalService caisseExternalService,
        RoleBoulangerieExternalService roleBoulangerieExternalService,
        MemberBoulangerExternalService memberBoulangerExternalService,
        StockProduitExternalService stockProduitExternalService, UtilisateurExternalService utilisateurExternalService,
        Clock clock
    ) {
        this.onboardingRepository = onboardingRepository;
        this.commonService = commonService;
        this.boulangerieExternalService = boulangerieExternalService;
        this.caisseExternalService = caisseExternalService;
        this.produitExternalService = produitExternalService;
        this.productionExternalService = productionExternalService;
        this.roleBoulangerieExternalService = roleBoulangerieExternalService;
        this.memberBoulangerExternalService = memberBoulangerExternalService;
        this.stockProduitExternalService = stockProduitExternalService;
        this.utilisateurExternalService = utilisateurExternalService;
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

                BoulangerieOnboardingInfo boulangerie = boulangerieExternalService
                    .creerPourOnboarding(
                        utilisateurUuid, nom, telephone, adresse, modeVente);

                boulangerieUuid = boulangerie.uuid();

                BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

                OnboardingRoleBoulangerieInfo role = roleBoulangerieExternalService
                    .creerRoleProprietaire(boulangerieUuid);

                memberBoulangerExternalService.creerMembreBoulangerie(
                    utilisateurUuid, boulangerieUuid, role.uuid()
                );

            } finally {
                BoulangerieContext.clear();
            }

        } else {

            try {
                BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

                boulangerieExternalService.modifierPourOnboarding(
                    boulangerieUuid,
                    nom,
                    telephone,
                    adresse,
                    modeVente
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

        verifierInformationsBoulangerieSeule(onboarding.getNomBoulangerie(), onboarding.getTelephoneBoulangerie());

        if (request.produits() == null || request.produits().isEmpty()) {

            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Au moins un produit doit être sélectionné."
            );
        }

        if (request.moyensPaiement() == null || request.moyensPaiement().isEmpty()) {

            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "Au moins un moyen de paiement doit être sélectionné."
            );
        }

        UUID boulangerieUuid = onboarding.getBoulangerieUuid();

        List<ProduitOnboardingCommand> produits = request.produits()
            .stream()
            .map(produit ->
                new ProduitOnboardingCommand(
                    produit.code(),
                    produit.nom(),
                    produit.prix(),
                    produit.categorieProduitCode()
                )
            )
            .toList();

        List<ProduitExternalService.ProduitOnboardingInfo> produitsEnregistres =
            produitExternalService.enregistrerDepuisOnboarding(boulangerieUuid, produits);

        List<ProductionOnboardingCommand> productions = request.produits()
            .stream()
            .map(produit -> {

                ProduitExternalService.ProduitOnboardingInfo
                    produitEnregistre = produitsEnregistres
                    .stream()
                    .filter(info ->
                        info.code().equals(StringUtils.normaliserChamps(produit.code()))
                    )
                    .findFirst()
                    .orElseThrow(() ->
                        new BusinessException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            "Produit introuvable après son " +
                                "enregistrement : "
                                + produit.code()
                        )
                    );

                return new ProductionOnboardingCommand(
                    produitEnregistre.uuid(),
                    produit.productionJournaliereEstimee()
                );
            })
            .toList();

        productionExternalService.enregistrerDepuisOnboarding(
            boulangerieUuid, utilisateurUuid, productions
        );

        List<OnboardingMoyenPaiementCommand> moyensPaiement = request.moyensPaiement()
            .stream()
            .map(moyenPaiement ->
                new OnboardingMoyenPaiementCommand(moyenPaiement.code()))
            .toList();

        caisseExternalService.configurerDepuisOnboarding(boulangerieUuid, moyensPaiement);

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

        boolean stockRenseigne = request != null
            && request.ingredients() != null
            && !request.ingredients().isEmpty();

        if (stockRenseigne) {

            List<OnboardingStockInitialIngredientCommand> ingredients = request.ingredients()
                .stream()
                .map(ingredient ->
                    new OnboardingStockInitialIngredientCommand(
                        ingredient.ingredientReferentielUuid(),
                        ingredient.quantite(),
                        ingredient.uniteStock()
                    )
                )
                .toList();

            stockProduitExternalService.initialiserStockDepuisOnboarding(
                onboarding.getBoulangerieUuid(), ingredients
            );

            onboarding.setCurrentStep(OnboardingStepCode.STOCK_INITIAL);

        } else {

            onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
        }

        preparerPourModification(onboarding);

        return toResponse(onboarding);
    }

    @Transactional
    public OnboardingRecapitulatifResponse rechercherRecapitulatif() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourRecapitulatif(onboarding);

        if (onboarding.getCurrentStep() == OnboardingStepCode.STOCK_INITIAL) {
            onboarding.setCurrentStep(OnboardingStepCode.VALIDATION);
            onboarding.setLastActivityAt(Instant.now(clock));
        }

        OnboardingRoleBoulangerieInfo role = roleBoulangerieExternalService.rechercherRoleProprietaire(
            onboarding.getBoulangerieUuid()
        );

        UtilisateurExternalInfo utilisateur = utilisateurExternalService.rechercherParUuid(utilisateurUuid);

        List<OnboardingRecapitulatifFonctionnaliteResponse> fonctionnalites = List.of();

        return new OnboardingRecapitulatifResponse(
            role.uuid(),
            role.code(),
            role.libelle(),
            onboarding.getNomBoulangerie(),
            onboarding.getTelephoneBoulangerie(),
            utilisateur.email(),
            onboarding.getAdresseBoulangerie(),
            fonctionnalites
        );
    }

    @Transactional
    public OnboardingResponse finaliserOnboarding() {

        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Onboarding onboarding = trouverParUtilisateur(utilisateurUuid);

        verifierOnboardingModifiable(onboarding);
        verifierDonneesCompletesPourFinalisation(onboarding);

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

    private void verifierDonneesCompletesPourRecapitulatif(Onboarding onboarding) {
        verifierInformationsBoulangerieSeule(onboarding.getNomBoulangerie(), onboarding.getTelephoneBoulangerie());

        if (onboarding.getBoulangerieUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "La boulangerie doit être créée avant le récapitulatif."
            );
        }
    }

    private void verifierDonneesCompletesPourFinalisation(Onboarding onboarding) {
        verifierInformationsBoulangerieSeule(onboarding.getNomBoulangerie(), onboarding.getTelephoneBoulangerie());

        if (onboarding.getBoulangerieUuid() == null) {
            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "La boulangerie doit être créée avant la finalisation."
            );
        }

        if (onboarding.getCurrentStep()
            != OnboardingStepCode.VALIDATION) {

            throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "L'onboarding doit être prêt pour la validation."
            );
        }
    }

    private void preparerPourModification(Onboarding onboarding) {
        onboarding.setOnboardingStatus(OnboardingStatus.EN_COURS);
        onboarding.setLastActivityAt(Instant.now(clock));
        onboarding.setCompletedAt(null);
        onboarding.setErrorCode(null);
        onboarding.setErrorMessage(null);
    }

    private Onboarding trouverParUtilisateur(UUID utilisateurUuid) {
        return onboardingRepository.findByUtilisateurUuid(utilisateurUuid)
            .orElseThrow(() -> new OnboardingNotFoundException(utilisateurUuid));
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
