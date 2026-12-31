package com.xalispain.produit.domain.model;

import com.xalispain.shared.model.Unite;
import com.xalispain.shared.persistence.BoulangerieAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "consommable_boulangerie",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_consommable_boulangerie_consommable",
            columnNames = {
                "boulangerie_uuid",
                "consommable_referentiel_uuid"
            }
        )
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ConsommableBoulangerie extends BoulangerieAwareEntity {

    @Column(name = "consommable_referentiel_uuid", nullable = false)
    private UUID consommableReferentielUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "unite_stock", nullable = false, length = 20)
    private Unite uniteStock;

    @Enumerated(EnumType.STRING)
    @Column(name = "unite_consommation", nullable = false, length = 20)
    private Unite uniteConsommation;

    @Column(
        name = "facteur_conversion",
        nullable = false,
        precision = 15,
        scale = 3
    )
    private BigDecimal facteurConversion;

    @Column(
        name = "cout_unitaire_moyen",
        precision = 15,
        scale = 2
    )
    private BigDecimal coutUnitaireMoyen;

    @Column(name = "fournisseur_uuid")
    private UUID fournisseurUuid;

    @Column(name = "necessite_autorisation", nullable = false)
    private boolean necessiteAutorisation;

    @Column(name = "numero_autorisation", length = 80)
    private String numeroAutorisation;

    @Column(name = "actif", nullable = false)
    private boolean actif;
}
