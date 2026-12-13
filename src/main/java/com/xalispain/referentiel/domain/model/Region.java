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

import java.util.UUID;

@Entity
@Table(name = "regions")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Region extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "pays_uuid", nullable = false, updatable = false)
    private UUID paysUuid;
}
