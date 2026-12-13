package com.xalispain.shared.persistence;

import com.xalispain.shared.tenant.BoulangerieContext;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Getter
@Setter
@MappedSuperclass
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class BoulangerieAwareEntity extends AuditableEntity {

    @Column(name = "boulangerie_uuid", nullable = false, updatable = false)
    private UUID boulangerieUuid;

    @PrePersist
    protected void assignBoulangerie() {
        UUID currentBoulangerie = BoulangerieContext.getBoulangerieUuid();

        if (currentBoulangerie == null) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Aucune boulangerie courante n'est disponible"
            );
        }

        if (boulangerieUuid == null) {
            boulangerieUuid = currentBoulangerie;
            return;
        }

        if (!boulangerieUuid.equals(currentBoulangerie)) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "La boulangerie de l'entité ne correspond pas à la boulangerie courante"
            );
        }
    }
}
