package com.xalispain.referentiel.domain.model;

import com.xalispain.shared.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "pays")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Pays extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(name = "code", nullable = false, unique = true, length = 2)
    private String code;

    @Column(name = "indicatif_telephonique", length = 10)
    private String indicatifTelephonique;
}
