package com.xalispain.utilisateur.application.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.service.OnboardingService;
import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.security.AuthenticatedUser;
import com.xalispain.shared.security.Contexte;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.utilis.StringUtils;
import com.xalispain.utilisateur.application.auth.dto.GoogleLoginRequest;
import com.xalispain.utilisateur.application.auth.dto.InscriptionResponse;
import com.xalispain.utilisateur.application.auth.dto.InscrireUtilisateurRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginResponse;
import com.xalispain.utilisateur.application.auth.exception.GoogleAccountConflictException;
import com.xalispain.utilisateur.application.auth.exception.IdentifiantsInvalidesException;
import com.xalispain.utilisateur.domain.model.Action;
import com.xalispain.utilisateur.domain.model.ContexteAction;
import com.xalispain.utilisateur.domain.model.MembreBoulangerie;
import com.xalispain.utilisateur.domain.model.MembreSaas;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.RoleAction;
import com.xalispain.utilisateur.domain.model.StatutMembre;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.ActionRepository;
import com.xalispain.utilisateur.infrastructure.persistence.MembreBoulangerieRepository;
import com.xalispain.utilisateur.infrastructure.persistence.MembreSaasRepository;
import com.xalispain.utilisateur.infrastructure.persistence.RoleActionRepository;
import com.xalispain.utilisateur.infrastructure.persistence.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthentificationService {

    private final UtilisateurRepository users;
    private final PasswordEncoder encoder;
    private final OnboardingService onboardingService;
    private final JwtService jwtService;
    private final GoogleTokenVerifierService googleTokenVerifierService;
    private final CommonService commonService;
    private final MembreBoulangerieRepository membreBoulangerieRepository;
    private final MembreSaasRepository membreSaasRepository;
    private final RoleActionRepository roleActionRepository;
    private final ActionRepository actionRepository;

    public AuthentificationService(
        UtilisateurRepository users,
        PasswordEncoder encoder,
        OnboardingService onboardingService,
        JwtService jwtService,
        GoogleTokenVerifierService googleTokenVerifierService,
        CommonService commonService,
        MembreBoulangerieRepository membreBoulangerieRepository,
        MembreSaasRepository membreSaasRepository,
        RoleActionRepository roleActionRepository,
        ActionRepository actionRepository
    ) {
        this.users = users;
        this.encoder = encoder;
        this.onboardingService = onboardingService;
        this.jwtService = jwtService;
        this.googleTokenVerifierService = googleTokenVerifierService;
        this.commonService = commonService;
        this.membreBoulangerieRepository = membreBoulangerieRepository;
        this.membreSaasRepository = membreSaasRepository;
        this.roleActionRepository = roleActionRepository;
        this.actionRepository = actionRepository;
    }

    @Transactional
    public InscriptionResponse inscrire(InscrireUtilisateurRequest request) {
        String email = StringUtils.normaliserEmail(request.email());
        if (email == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Email obligatoire."
            );
        }

        if (users.existsByEmailIgnoreCase(email)) {
            throw new BusinessException(ErrorCode.CONFLICT, email);
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom().trim());
        utilisateur.setPrenom(request.prenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encoder.encode(request.motDePasse()));
        utilisateur.setProviderAuthentification(ProviderAuthentification.LOCAL);
        utilisateur.setRecordStatus(RecordStatus.ACTIVE);

        Utilisateur saved = users.saveAndFlush(utilisateur);

        onboardingService.creer(saved.getUuid());

        return toInscriptionResponse(saved);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = StringUtils.normaliserEmail(request.email());
        if (email == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Email obligatoire."
            );
        }

        Utilisateur utilisateur = users.findByEmailIgnoreCase(email)
            .orElseThrow(IdentifiantsInvalidesException::new);

        if (utilisateur.getRecordStatus() != RecordStatus.ACTIVE) {
            throw new IdentifiantsInvalidesException();
        }

        if (
            utilisateur.getMotDePasse() == null
                || !encoder.matches(
                request.motDePasse(),
                utilisateur.getMotDePasse()
            )
        ) {
            throw new IdentifiantsInvalidesException();
        }

        return construireSession(utilisateur);
    }

    @Transactional(readOnly = true)
    public LoginResponse actualiserSession() {
        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Utilisateur utilisateur = users.findByUuid(utilisateurUuid)
            .orElseThrow(IdentifiantsInvalidesException::new);

        if (utilisateur.getRecordStatus() != RecordStatus.ACTIVE) {
            throw new IdentifiantsInvalidesException();
        }

        return construireSession(utilisateur);
    }

    @Transactional
    public LoginResponse loginAvecGoogle(GoogleLoginRequest request) {
        GoogleIdToken.Payload payload = googleTokenVerifierService.verifier(request.idToken());
        String googleSubject = payload.getSubject();
        String email = StringUtils.normaliserEmail(payload.getEmail());
        if (email == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Email obligatoire."
            );
        }

        Utilisateur utilisateur = users.findByGoogleSubject(googleSubject).orElse(null);
        if (utilisateur == null) {
            utilisateur = users.findByEmailIgnoreCase(email).orElse(null);
            if (utilisateur != null) {
                throw new GoogleAccountConflictException();
            }

            utilisateur = new Utilisateur();
            utilisateur.setNom(StringUtils.valeurOuInconnu((String) payload.get("family_name")));
            utilisateur.setPrenom(StringUtils.valeurOuInconnu((String) payload.get("given_name")));
            utilisateur.setEmail(email);
            utilisateur.setGoogleSubject(googleSubject);
            utilisateur.setMotDePasse(null);
            utilisateur.setProviderAuthentification(ProviderAuthentification.GOOGLE);
            utilisateur.setRecordStatus(RecordStatus.ACTIVE);

            utilisateur = users.saveAndFlush(utilisateur);

            onboardingService.creer(utilisateur.getUuid());
        }

        if (utilisateur.getRecordStatus() != RecordStatus.ACTIVE) {
            throw new IdentifiantsInvalidesException();
        }

        return construireSession(utilisateur);
    }

    private LoginResponse construireSession(Utilisateur utilisateur) {
        UUID utilisateurUuid = utilisateur.getUuid();

        MembreSaas membreSaas = membreSaasRepository
            .findByUtilisateurUuid(utilisateurUuid)
            .filter(MembreSaas::isActif)
            .orElse(null);

        if (membreSaas != null) {
            return construireSessionSaas(membreSaas);
        }

        OnboardingResponse onboarding =
            onboardingService.rechercherParUtilisateurOuNull(utilisateurUuid);

        if (onboarding != null
            && onboarding.onboardingStatus() == OnboardingStatus.EN_COURS) {

            return construireSessionOnboarding(utilisateurUuid, onboarding);
        }

        List<MembreBoulangerie> membres =
            membreBoulangerieRepository.findAllByUtilisateurUuidAndStatut(
                utilisateurUuid,
                StatutMembre.ACTIF
            );

        if (membres.size() == 1) {
            return construireSessionBoulangerie(
                membres.getFirst(),
                onboarding
            );
        }

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
            utilisateurUuid,
            null,
            null,
            null,
            null,
            Set.of(),
            onboarding == null ? null : onboarding.onboardingStatus(),
            onboarding == null ? null : onboarding.currentStep()
        );

        return construireLoginResponse(authenticatedUser);
    }

    private LoginResponse construireSessionOnboarding(UUID utilisateurUuid, OnboardingResponse onboarding) {
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
            utilisateurUuid,
            null,
            null,
            Contexte.ONBOARDING,
            null,
            Set.of(),
            onboarding.onboardingStatus(),
            onboarding.currentStep()
        );

        return construireLoginResponse(authenticatedUser);
    }

    private LoginResponse construireSessionSaas(MembreSaas membreSaas) {
        UUID roleSaasUuid = membreSaas.getRole().getUuid();

        Set<String> actions = rechercherActionsSaas(roleSaasUuid);

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
            membreSaas.getUtilisateurUuid(),
            null,
            membreSaas.getRole().getCode(),
            Contexte.SAAS,
            ContexteAction.SAAS,
            actions,
            null,
            null
        );

        return construireLoginResponse(authenticatedUser);
    }

    private LoginResponse construireSessionBoulangerie(
        MembreBoulangerie membreBoulangerie,
        OnboardingResponse onboarding
    ) {
        UUID roleBoulangerieUuid = membreBoulangerie.getRole().getUuid();

        Set<String> actions =
            rechercherActionsBoulangerie(roleBoulangerieUuid);

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
            membreBoulangerie.getUtilisateurUuid(),
            membreBoulangerie.getBoulangerieUuid(),
            membreBoulangerie.getRole().getCode(),
            Contexte.BOULANGERIE,
            ContexteAction.BOULANGERIE,
            actions,
            onboarding == null
                ? null
                : onboarding.onboardingStatus(),
            onboarding == null
                ? null
                : onboarding.currentStep()
        );

        return construireLoginResponse(authenticatedUser);
    }

    private Set<String> rechercherActionsSaas(UUID roleSaasUuid) {
        return roleActionRepository.findAllByRoleSaasUuid(roleSaasUuid)
            .stream()
            .map(RoleAction::getActionUuid)
            .map(actionRepository::findByUuid)
            .flatMap(java.util.Optional::stream)
            .filter(Action::isActive)
            .filter(action -> action.getContexte() == ContexteAction.SAAS)
            .map(Action::getCode)
            .collect(Collectors.toUnmodifiableSet());
    }

    private Set<String> rechercherActionsBoulangerie(UUID roleBoulangerieUuid) {
        return roleActionRepository
            .findAllByRoleBoulangerieUuid(roleBoulangerieUuid)
            .stream()
            .map(RoleAction::getActionUuid)
            .map(actionRepository::findByUuid)
            .flatMap(java.util.Optional::stream)
            .filter(Action::isActive)
            .filter(action -> action.getContexte() == ContexteAction.BOULANGERIE)
            .map(Action::getCode)
            .collect(Collectors.toUnmodifiableSet());
    }

    private LoginResponse construireLoginResponse(
        AuthenticatedUser authenticatedUser
    ) {
        String token = jwtService.generateToken(authenticatedUser);

        return new LoginResponse(
            token,
            "Bearer",
            authenticatedUser.utilisateurUuid(),
            authenticatedUser.boulangerieUuid(),
            authenticatedUser.role(),
            authenticatedUser.contexte(),
            authenticatedUser.contexteAction(),
            authenticatedUser.actions(),
            authenticatedUser.onboardingStatus(),
            authenticatedUser.onboardingStep()
        );
    }

    private InscriptionResponse toInscriptionResponse(Utilisateur utilisateur) {
        return new InscriptionResponse(
            utilisateur.getUuid(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getProviderAuthentification(),
            true,
            utilisateur.getRecordStatus()
        );
    }
}
