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
@Table(name = "devises")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Devise extends BaseEntity {

    @Column(nullable = false, unique = true, length = 3)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Column(length = 10)
    private String symbole;

    @Column(name = "nombre_decimales", nullable = false)
    private int nombreDecimales;
}
