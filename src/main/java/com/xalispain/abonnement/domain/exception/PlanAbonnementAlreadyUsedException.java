package com.xalispain.abonnement.domain.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PlanAbonnementAlreadyUsedException extends RuntimeException {

    private final UUID entrepriseUuid;
    private final UUID planUuid;

    public PlanAbonnementAlreadyUsedException(
            UUID entrepriseUuid,
            UUID planUuid
    ) {
        super(
                "L'entreprise " + entrepriseUuid
                        + " a déjà utilisé le plan d'abonnement "
                        + planUuid
                        + "."
        );
        this.entrepriseUuid = entrepriseUuid;
        this.planUuid = planUuid;
    }

}
