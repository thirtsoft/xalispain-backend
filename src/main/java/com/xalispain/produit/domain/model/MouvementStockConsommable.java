package com.xalispain.produit.domain.model;

import com.xalispain.shared.persistence.BoulangerieAwareEntity;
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
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "mouvement_stock_consommable")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MouvementStockConsommable extends BoulangerieAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "stock_consommable_uuid",
        referencedColumnName = "uuid",
        nullable = false
    )
    private StockConsommable stockConsommable;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private TypeMouvementStock type;

    @Column(
        name = "quantite",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal quantite;

    @Column(
        name = "quantite_avant",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal quantiteAvant;

    @Column(
        name = "quantite_apres",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal quantiteApres;

    @Column(name = "date_mouvement", nullable = false)
    private LocalDateTime dateMouvement;

    @Column(name = "reference_uuid")
    private UUID referenceUuid;

    @Column(name = "motif", length = 255)
    private String motif;
}
