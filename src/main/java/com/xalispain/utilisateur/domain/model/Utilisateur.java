package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "utilisateur")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Utilisateur extends AuditableEntity {

    @Column(name = "boulangerie_uuid")
    private UUID boulangerieUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id")
    private Role role;

    @Column(name = "nom", nullable = false, length = 120)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 120)
    private String prenom;

    @Column(name = "mobile", length = 30)
    private String mobile;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "mot_de_passe")
    private String motDePasse;

    @Column(name = "google_subject", unique = true)
    private String googleSubject;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_authentification", nullable = false, length = 20)
    private ProviderAuthentification providerAuthentification;
}
