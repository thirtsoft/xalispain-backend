package com.xalispain.abonnement.domain.exception;

import com.xalispain.shared.exception.ConflictException;

public class PlanAbonnementCodeAlreadyExistsException extends ConflictException {
    public PlanAbonnementCodeAlreadyExistsException(String code) {
        super("Le code du plan d'abonnement '" + code + "' existe déjà.");
    }
}
