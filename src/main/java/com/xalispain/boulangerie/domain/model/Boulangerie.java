package com.xalispain.boulangerie.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "boulangerie")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Boulangerie extends AuditableEntity {

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(name = "raison_sociale", length = 150)
    private String raisonSociale;

    @Column(name = "numero_identification_fiscal", length = 30)
    private String numeroIdentificationFiscal;

    @Column(name = "registre_commerce", length = 50)
    private String registreCommerce;

    @Column(length = 30)
    private String telephone;

    @Column(length = 120)
    private String email;

    @Column(length = 250)
    private String adresse;

    @Column(length = 50)
    private String ville;

    @Column(name = "pays_uuid", nullable = false)
    private UUID paysUuid;

    @Column(name = "region_uuid")
    private UUID regionUuid;

    @Column(name = "devise_uuid", nullable = false)
    private UUID deviseUuid;

    @Column(name = "tva_taux")
    private BigDecimal tauxTva;
}
