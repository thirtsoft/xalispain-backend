package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.utilisateur.application.dto.CreerUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.ModifierUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.UtilisateurResponse;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.Role;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.RoleRepository;
import com.xalispain.utilisateur.infrastructure.persistence.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class UtilisateurService {

    private final UtilisateurRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public UtilisateurService(UtilisateurRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    public UtilisateurResponse creer(CreerUtilisateurRequest r) {
        String email = norm(r.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new BusinessException(ErrorCode.CONFLICT, email);
        }

        Role role = findRole(r.roleUuid());

        ProviderAuthentification p = r.providerAuthentification() == null
            ? ProviderAuthentification.LOCAL : r.providerAuthentification();

        if (p == ProviderAuthentification.LOCAL && r.motDePasse() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "password obligatoire");
        }

        Utilisateur u = new Utilisateur();
        u.setBoulangerieUuid(r.boulangerieUuid());
        u.setRole(role);
        u.setNom(r.nom().trim());
        u.setPrenom(r.prenom().trim());
        u.setEmail(email);
        u.setProviderAuthentification(p);
        u.setRecordStatus(RecordStatus.ACTIVE);

        if (p == ProviderAuthentification.LOCAL) {
            u.setMotDePasse(encoder.encode(r.motDePasse()));
        }

        return toResponse(users.save(u));
    }

    public UtilisateurResponse modifier(UUID id, ModifierUtilisateurRequest r) {
        Utilisateur u = find(id);
        String email = norm(r.email());
        if (users.existsByEmailIgnoreCaseAndUuidNot(email, id)) {
            throw new BusinessException(ErrorCode.CONFLICT, email);
        }

        u.setRole(findRole(r.roleUuid()));
        u.setNom(r.nom().trim());
        u.setPrenom(r.prenom().trim());
        u.setEmail(email);

        return toResponse(u);
    }

    public UtilisateurResponse rechercherParUuid(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public void rattacherEntreprise(UUID utilisateurUuid, UUID entrepriseUuid) {
        Utilisateur utilisateur = find(utilisateurUuid);
        utilisateur.setBoulangerieUuid(entrepriseUuid);
        users.save(utilisateur);
    }

    @Transactional
    public void affecterRole(UUID utilisateurUuid, UUID roleUuid) {
        Utilisateur utilisateur = find(utilisateurUuid);
        utilisateur.setRole(findRole(roleUuid));
    }

    public void desactiver(UUID id) {
        find(id).setRecordStatus(RecordStatus.INACTIVE);
    }

    private Utilisateur find(UUID id) {
        return users.findByUuid(id).orElseThrow(() ->
            new ResourceNotFoundException(
                "Utilisateur introuvable."
            ));
    }

    private Role findRole(UUID id) {
        return roles.findByUuid(id).orElseThrow(() ->
            new ResourceNotFoundException(
                "Rôle introuvable."
            ));
    }

    private String norm(String v) {
        return v.trim().toLowerCase(Locale.ROOT);
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return new UtilisateurResponse(
            u.getUuid(),
            u.getBoulangerieUuid(),
            u.getRole().getUuid(),
            u.getRole().getCode(),
            u.getNom(),
            u.getPrenom(),
            u.getEmail(),
            u.getProviderAuthentification(),
            u.getRecordStatus()
        );
    }

}
