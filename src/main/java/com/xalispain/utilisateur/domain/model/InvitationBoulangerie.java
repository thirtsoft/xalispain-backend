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
@Table(name = "invitation_boulangerie")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvitationBoulangerie extends AuditableEntity {

    @Column(name = "boulangerie_uuid", nullable = false)
    private UUID boulangerieUuid;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "mobile", length = 30)
    private String mobile;

    @Column(name = "role_uuid", nullable = false)
    private UUID roleUuid;

    @Column(name = "token", nullable = false, unique = true, length = 120)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutInvitation statut;

    @Column(name = "expire_at", nullable = false)
    private LocalDateTime expireAt;

    @Column(name = "acceptee_at")
    private LocalDateTime accepteeAt;
}
