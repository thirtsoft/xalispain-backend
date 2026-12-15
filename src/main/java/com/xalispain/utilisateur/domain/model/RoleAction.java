package com.xalispain.utilisateur.domain.model;

import com.xalispain.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(
    name = "role_action",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_role_action",
            columnNames = {"role_boulangerie_uuid", "role_saas_uuid", "action_uuid"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleAction extends AuditableEntity {

    @Column(name = "role_boulangerie_uuid")
    private UUID roleBoulangerieUuid;

    @Column(name = "role_saas_uuid")
    private UUID roleSaasUuid;

    @Column(name = "action_uuid", nullable = false)
    private UUID actionUuid;
}
