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
@Table(name = "membre_boulangerie")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembreBoulangerie extends AuditableEntity {

    @Column(name = "utilisateur_uuid", nullable = false)
    private UUID utilisateurUuid;

    @Column(name = "boulangerie_uuid", nullable = false)
    private UUID boulangerieUuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_uuid", referencedColumnName = "uuid", nullable = false)
    private RoleBoulangerie role;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutMembre statut;
}
