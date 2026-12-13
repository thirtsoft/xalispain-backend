package com.xalispain.utilisateur.application.auth.exception;


public class GoogleTokenInvalideException extends RuntimeException {

    public GoogleTokenInvalideException() {
        super("Le token Google est invalide.");
    }
}
