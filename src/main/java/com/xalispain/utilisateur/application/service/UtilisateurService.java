package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.utilis.StringUtils;
import com.xalispain.utilisateur.application.dto.CreerUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.ModifierUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.UtilisateurResponse;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UtilisateurService {

    private final UtilisateurRepository users;
    private final PasswordEncoder encoder;

    public UtilisateurService(UtilisateurRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UtilisateurResponse creer(CreerUtilisateurRequest request) {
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

        ProviderAuthentification provider = request.providerAuthentification() == null
            ? ProviderAuthentification.LOCAL : request.providerAuthentification();

        if (
            provider == ProviderAuthentification.LOCAL
                && (request.motDePasse() == null
                || request.motDePasse().isBlank())
        ) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mot de passe obligatoire.");
        }

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom(request.nom().trim());
        utilisateur.setPrenom(request.prenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setProviderAuthentification(provider);
        utilisateur.setRecordStatus(RecordStatus.ACTIVE);

        if (provider == ProviderAuthentification.LOCAL) {
            utilisateur.setMotDePasse(encoder.encode(request.motDePasse()));
        }

        return toResponse(users.save(utilisateur));
    }

    public UtilisateurResponse modifier(UUID utilisateurUuid, ModifierUtilisateurRequest request) {
        Utilisateur utilisateur = find(utilisateurUuid);
        String email = StringUtils.normaliserEmail(request.email());
        if (email == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Email obligatoire."
            );
        }
        if (users.existsByEmailIgnoreCaseAndUuidNot(email, utilisateurUuid)) {
            throw new BusinessException(ErrorCode.CONFLICT, email);
        }

        utilisateur.setNom(request.nom().trim());
        utilisateur.setPrenom(request.prenom().trim());
        utilisateur.setEmail(email);

        if (request.mobile() != null) {
            utilisateur.setMobile(request.mobile().isBlank()
                ? null : request.mobile().trim()
            );
        }

        return toResponse(utilisateur);
    }

    public void rattacherBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid) {
    }

    public void affecterRole(UUID utilisateurUuid, UUID roleUuid) {
    }

    public UtilisateurResponse rechercherParUuid(UUID utilisateurUuid) {
        return toResponse(find(utilisateurUuid));
    }

    public void desactiver(UUID utilisateurUuid) {
        Utilisateur utilisateur = find(utilisateurUuid);
        utilisateur.setRecordStatus(RecordStatus.INACTIVE);
    }

    private Utilisateur find(UUID utilisateurUuid) {
        return users.findByUuid(utilisateurUuid).orElseThrow(() ->
            new ResourceNotFoundException("Utilisateur introuvable."));
    }

    private UtilisateurResponse toResponse(Utilisateur utilisateur) {
        return new UtilisateurResponse(
            utilisateur.getUuid(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getMobile(),
            utilisateur.getEmail(),
            utilisateur.getProviderAuthentification(),
            utilisateur.getRecordStatus()
        );
    }
}
