package com.xalispain.boulangerie.domain.model;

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
import java.time.LocalTime;

@Entity
@Table(name = "parametres_boulangerie")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ParametresBoulangerie extends BoulangerieAwareEntity {

    @Column(name = "heure_ouverture")
    private LocalTime heureOuverture;

    @Column(name = "heure_fermeture")
    private LocalTime heureFermeture;

    @Column(name = "heure_debut_solde")
    private LocalTime heureDebutSolde;

    @Column(name = "heure_fin_solde")
    private LocalTime heureFinSolde;

    @Column(name = "objectif_yield_farine")
    private BigDecimal objectifYieldFarine;

    @Column(name = "seuil_alerte_ecart_caisse")
    private BigDecimal seuilAlerteEcartCaisse;

    @Column(name = "nb_caisses_physiques")
    private int nbCaissesPhysiques;

    @Column(name = "module_livreurs_actif")
    private boolean moduleLivreursActif;

    @Column(name = "module_restaurants_actif")
    private boolean moduleRestaurantsActif;

    @Column(name = "module_evenementiel_actif")
    private boolean moduleEvenementielActif;

    @Column(name = "module_consommables_actif")
    private boolean moduleConsommablesActif;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_vente", nullable = false, length = 20)
    private ModeVente modeVente;
}
