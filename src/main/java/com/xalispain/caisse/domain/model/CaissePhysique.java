package com.xalispain.caisse.domain.model;

import com.xalispain.shared.persistence.BoulangerieAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(
    name = "caisse_physique",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_caisse_physique_boulangerie_code",
            columnNames = {"boulangerie_uuid", "code"}
        )
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CaissePhysique extends BoulangerieAwareEntity {

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "principale", nullable = false)
    private boolean principale;
}
