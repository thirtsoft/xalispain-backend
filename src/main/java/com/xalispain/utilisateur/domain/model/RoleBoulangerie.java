package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "role_boulangerie")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoleBoulangerie extends AuditableEntity {

    @Column(name = "boulangerie_uuid", nullable = false)
    private UUID boulangerieUuid;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "systeme", nullable = false)
    private boolean systeme;

    // PROPRIETAIRE
    //GERANT
    //CAISSIER
    //BOULANGER
}
