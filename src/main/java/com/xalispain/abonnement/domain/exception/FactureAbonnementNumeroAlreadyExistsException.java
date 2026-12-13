package com.xalispain.abonnement.domain.exception;

import com.xalispain.shared.exception.ConflictException;

public class FactureAbonnementNumeroAlreadyExistsException extends ConflictException {
    public FactureAbonnementNumeroAlreadyExistsException(String numero) {
        super("Le numéro de facture '" + numero + "' existe déjà.");
    }
}
