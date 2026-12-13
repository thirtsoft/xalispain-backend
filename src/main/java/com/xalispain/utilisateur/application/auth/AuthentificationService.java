package com.xalispain.utilisateur.application.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.service.OnboardingService;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.security.AuthenticatedUser;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.service.CommonService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.utilisateur.application.auth.dto.GoogleLoginRequest;
import com.xalispain.utilisateur.application.auth.dto.InscriptionResponse;
import com.xalispain.utilisateur.application.auth.dto.InscrireUtilisateurRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginResponse;
import com.xalispain.utilisateur.application.auth.exception.GoogleAccountConflictException;
import com.xalispain.utilisateur.application.auth.exception.IdentifiantsInvalidesException;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.TypeRole;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthentificationService {

    private final UtilisateurRepository users;
    private final PasswordEncoder encoder;
    private final OnboardingService onboardingService;
    private final JwtService jwtService;
    private final GoogleTokenVerifierService googleTokenVerifierService;
    private final CommonService commonService;

    public AuthentificationService(
        UtilisateurRepository users,
        PasswordEncoder encoder,
        OnboardingService onboardingService,
        JwtService jwtService,
        GoogleTokenVerifierService googleTokenVerifierService,
        CommonService commonService) {

        this.users = users;
        this.encoder = encoder;
        this.onboardingService = onboardingService;
        this.jwtService = jwtService;
        this.googleTokenVerifierService = googleTokenVerifierService;
        this.commonService = commonService;
    }

    @Transactional
    public InscriptionResponse inscrire(InscrireUtilisateurRequest request) {

        String email = normaliserEmail(request.email());

        if (users.existsByEmailIgnoreCase(email)) {
            throw new BusinessException(ErrorCode.CONFLICT, email);
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom().trim());
        utilisateur.setPrenom(request.prenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encoder.encode(request.motDePasse()));
        utilisateur.setProviderAuthentification(ProviderAuthentification.LOCAL);
        utilisateur.setBoulangerieUuid(null);
        utilisateur.setRole(null);
        utilisateur.setRecordStatus(RecordStatus.ACTIVE);

        Utilisateur saved = users.saveAndFlush(utilisateur);

        onboardingService.creer(saved.getUuid());

        return toInscriptionResponse(saved);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = normaliserEmail(request.email());

        Utilisateur utilisateur = users.findByEmailIgnoreCase(email).orElseThrow(IdentifiantsInvalidesException::new);

        if (utilisateur.getRecordStatus() != RecordStatus.ACTIVE) {
            throw new IdentifiantsInvalidesException();
        }

        if (utilisateur.getMotDePasse() == null || !encoder.matches(request.motDePasse(), utilisateur.getMotDePasse())) {

            throw new IdentifiantsInvalidesException();
        }

        return construireSession(utilisateur);
    }

    @Transactional(readOnly = true)
    public LoginResponse actualiserSession() {

        UUID utilisateurUuid = commonService.getCurrentUserUuid();

        Utilisateur utilisateur = users.findByUuid(utilisateurUuid).orElseThrow(IdentifiantsInvalidesException::new);

        if (utilisateur.getRecordStatus() != RecordStatus.ACTIVE) {
            throw new IdentifiantsInvalidesException();
        }

        return construireSession(utilisateur);
    }

    @Transactional
    public LoginResponse loginAvecGoogle(GoogleLoginRequest request) {

        GoogleIdToken.Payload payload = googleTokenVerifierService.verifier(request.idToken());

        String googleSubject = payload.getSubject();
        String email = normaliserEmail(payload.getEmail());

        Utilisateur utilisateur = users.findByGoogleSubject(googleSubject).orElse(null);

        if (utilisateur == null) {

            utilisateur = users.findByEmailIgnoreCase(email).orElse(null);

            if (utilisateur != null) {
                throw new GoogleAccountConflictException();
            }

            utilisateur = new Utilisateur();

            utilisateur.setNom(valeurOuInconnu((String) payload.get("family_name")));
            utilisateur.setPrenom(valeurOuInconnu((String) payload.get("given_name")));
            utilisateur.setEmail(email);
            utilisateur.setGoogleSubject(googleSubject);
            utilisateur.setMotDePasse(null);
            utilisateur.setProviderAuthentification(ProviderAuthentification.GOOGLE);
            utilisateur.setBoulangerieUuid(null);
            utilisateur.setRole(null);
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

        String role = utilisateur.getRole() == null ? null : utilisateur.getRole().getCode();

        TypeRole typeRole = utilisateur.getRole() == null ? null : utilisateur.getRole().getTypeRole();

        Set<String> permissions = Set.of();

        OnboardingResponse onboarding = onboardingService.rechercherParUtilisateur(utilisateur.getUuid());

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
            utilisateur.getUuid(),
            utilisateur.getBoulangerieUuid(),
            role,
            permissions,
            onboarding.onboardingStatus(),
            onboarding.currentStep()
        );

        String token = jwtService.generateToken(authenticatedUser);

        return new LoginResponse(
            token,
            "Bearer",
            authenticatedUser.utilisateurUuid(),
            authenticatedUser.boulangerieUuid(),
            authenticatedUser.role(),
            typeRole,
            authenticatedUser.permissions(),
            authenticatedUser.onboardingStatus(),
            authenticatedUser.onboardingStep()
        );
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String valeurOuInconnu(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "Utilisateur";
        }

        return valeur.trim();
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
