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

import java.util.UUID;

@Entity
@Table(
    name = "moyen_paiement_boulangerie",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_moyen_paiement_boulangerie",
            columnNames = {"boulangerie_uuid", "moyen_paiement_uuid"}
        )
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MoyenPaiementBoulangerie extends BoulangerieAwareEntity {

    @Column(name = "moyen_paiement_uuid", nullable = false)
    private UUID moyenPaiementUuid;

    @Column(name = "actif", nullable = false)
    private boolean actif;
}
