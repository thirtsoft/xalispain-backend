package com.xalispain.utilisateur.application.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.xalispain.shared.config.GoogleAuthProperties;
import com.xalispain.utilisateur.application.auth.exception.GoogleTokenInvalideException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Service
public class GoogleTokenVerifierService {

    private final GoogleAuthProperties properties;

    private GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifierService(
        GoogleAuthProperties properties
    ) {
        this.properties = properties;
    }

    @PostConstruct
    void initialize() {
        if (properties.clientId() == null
            || properties.clientId().isBlank()) {

            throw new IllegalStateException(
                "La configuration GOOGLE_CLIENT_ID est obligatoire."
            );
        }

        this.verifier = new GoogleIdTokenVerifier.Builder(
            new NetHttpTransport(),
            GsonFactory.getDefaultInstance()
        )
            .setAudience(
                Collections.singletonList(properties.clientId())
            )
            .build();
    }

    public GoogleIdToken.Payload verifier(String idToken) {
        try {
            GoogleIdToken googleIdToken =
                verifier.verify(idToken);

            if (googleIdToken == null) {
                throw new GoogleTokenInvalideException();
            }

            GoogleIdToken.Payload payload =
                googleIdToken.getPayload();

            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new GoogleTokenInvalideException();
            }

            return payload;

        } catch (GoogleTokenInvalideException exception) {
            throw exception;

        } catch (
            GeneralSecurityException | IOException exception
        ) {
            throw new GoogleTokenInvalideException();
        }
    }
}
