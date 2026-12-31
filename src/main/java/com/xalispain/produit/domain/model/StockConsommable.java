package com.xalispain.produit.domain.model;

import com.xalispain.shared.persistence.BoulangerieAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(
    name = "stock_consommable",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_stock_consommable_boulangerie_consommable",
            columnNames = {
                "boulangerie_uuid",
                "consommable_boulangerie_uuid"
            }
        )
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StockConsommable extends BoulangerieAwareEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "consommable_boulangerie_uuid",
        referencedColumnName = "uuid",
        nullable = false,
        unique = true
    )
    private ConsommableBoulangerie consommableBoulangerie;

    @Column(
        name = "quantite_actuelle",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal quantiteActuelle;

    @Column(
        name = "seuil_alerte",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal seuilAlerte;

    @Column(
        name = "stock_securite",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal stockSecurite;

    @Column(
        name = "consommation_journaliere_moyenne",
        precision = 15,
        scale = 3
    )
    private BigDecimal consommationJournaliereMoyenne;

    @Column(name = "delai_approvisionnement_jours")
    private Integer delaiApprovisionnementJours;
}
