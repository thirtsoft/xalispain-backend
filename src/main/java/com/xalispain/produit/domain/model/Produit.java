package com.xalispain.produit.domain.model;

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

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "produit",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_produit_boulangerie_code",
            columnNames = {"boulangerie_uuid", "code"}
        )
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Produit extends BoulangerieAwareEntity {

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "categorie_produit_uuid", nullable = false)
    private UUID categorieProduitUuid;

    @Column(name = "prix_vente", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixVente;

    @Column(name = "poids_g")
    private Integer poidsG;

    @Column(name = "unite", nullable = false, length = 30)
    private String unite;

    @Column(name = "production_journaliere_estimee")
    private Integer productionJournaliereEstimee;

    @Column(name = "est_revendu", nullable = false)
    private boolean estRevendu;

    @Column(name = "cout_achat", precision = 10, scale = 2)
    private BigDecimal coutAchat;

    @Column(name = "gere_stock", nullable = false)
    private boolean gereStock;

    @Column(name = "stock_actuel", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockActuel;

    @Column(name = "seuil_alerte", precision = 12, scale = 3)
    private BigDecimal seuilAlerte;

    @Column(name = "duree_conservation_jours")
    private Integer dureeConservationJours;

    @Column(name = "actif", nullable = false)
    private boolean actif;
}
