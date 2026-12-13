package com.xalispain.abonnement.domain.exception;

import com.xalispain.shared.exception.ConflictException;

import java.util.UUID;

public class FonctionnaliteAlreadyExistsException extends ConflictException {
    public FonctionnaliteAlreadyExistsException(UUID planUuid, String code) {
        super("La fonctionnalité '" + code + "' existe déjà pour le plan " + planUuid + ".");
    }
}
