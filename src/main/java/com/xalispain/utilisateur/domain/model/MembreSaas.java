package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "membre_saas")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MembreSaas extends AuditableEntity {

    @Column(name = "utilisateur_uuid", nullable = false, unique = true)
    private UUID utilisateurUuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_uuid", referencedColumnName = "uuid", nullable = false)
    private RoleSaas role;

    @Column(name = "actif", nullable = false)
    private boolean actif;
}
