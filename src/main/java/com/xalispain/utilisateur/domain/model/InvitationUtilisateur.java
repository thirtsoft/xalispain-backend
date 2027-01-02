package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "invitation_utilisateur")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvitationUtilisateur extends AuditableEntity {

    @Column(name = "boulangerie_uuid")
    private UUID boulangerieUuid;

    @Column(name = "role_boulangerie_uuid")
    private UUID roleBoulangerieUuid;

    @Column(name = "role_saas_uuid")
    private UUID roleSaasUuid;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "mobile", length = 30)
    private String mobile;

    @Column(name = "token_hash", nullable = false, unique = true, length = 128)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutInvitation statut;

    @Column(name = "expire_at", nullable = false)
    private LocalDateTime expireAt;

    @Column(name = "acceptee_at")
    private LocalDateTime accepteeAt;
}
