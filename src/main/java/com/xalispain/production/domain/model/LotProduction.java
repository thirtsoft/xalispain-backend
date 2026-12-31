package com.xalispain.production.domain.model;

import com.xalispain.shared.persistence.BoulangerieAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "lot_production")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class LotProduction extends BoulangerieAwareEntity {

    @Column(name = "produit_uuid", nullable = false)
    private UUID produitUuid;

    @Column(name = "recette_uuid")
    private UUID recetteUuid;

    @Column(name = "date_production", nullable = false)
    private LocalDate dateProduction;

    @Column(name = "heure_production", nullable = false)
    private LocalTime heureProduction;

    @Column(name = "fournee_numero", nullable = false)
    private Integer fourneeNumero;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_fournee", nullable = false, length = 30)
    private TypeFournee typeFournee;

    @Column(name = "quantite_produite", nullable = false)
    private Integer quantiteProduite;

    @Column(name = "quantite_rebut", nullable = false)
    private Integer quantiteRebut;

    @Column(name = "employe_uuid", nullable = false)
    private UUID employeUuid;

    @Column(name = "cout_farine", precision = 12, scale = 2)
    private BigDecimal coutFarine;
}
