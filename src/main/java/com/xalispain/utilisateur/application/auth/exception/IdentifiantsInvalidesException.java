package com.xalispain.utilisateur.application.auth.exception;


import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;

public class IdentifiantsInvalidesException extends BusinessException {

    public IdentifiantsInvalidesException() {
        super(
            ErrorCode.VALIDATION_ERROR,
            "Adresse email ou mot de passe incorrect."
        );
    }
}
