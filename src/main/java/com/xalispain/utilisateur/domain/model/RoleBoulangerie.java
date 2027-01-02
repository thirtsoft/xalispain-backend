package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.BoulangerieAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "role_boulangerie",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_role_boulangerie_code", columnNames = {"boulangerie_uuid", "code"})
    }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoleBoulangerie extends BoulangerieAwareEntity {

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    @Column(name = "systeme", nullable = false)
    private boolean systeme;
}
