package com.xalispain.referentiel.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(
    name = "category_produit",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_category_produit_code", columnNames = "code")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryProduit extends AuditableEntity {

    @Column(name = "code", nullable = false, length = 50, updatable = false)
    private String code;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "description", length = 255)
    private String description;

    // PAIN,
    //
    //    VIENNOISERIE,
    //
    //    PATISSERIE,
    //
    //    REVENTE,
    //
    //    BOISSON
}
