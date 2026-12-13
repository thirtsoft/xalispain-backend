package com.xalispain.shared.security;

import com.xalispain.onboarding.domain.model.OnboardingStatus;
import com.xalispain.onboarding.domain.model.OnboardingStepCode;
import com.xalispain.shared.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey signingKey;

    public JwtService(
        JwtProperties properties,
        SecretKey signingKey
    ) {
        this.properties = properties;
        this.signingKey = signingKey;
    }

    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiration = now.plus(properties.expiration());

        return Jwts.builder()
            .subject(user.utilisateurUuid().toString())
            .claim(
                "boulangerieUuid",
                user.boulangerieUuid() == null
                    ? null
                    : user.boulangerieUuid().toString()
            )
            .claim("role", user.role())
            .claim("permissions", user.permissions())
            .claim(
                "onboardingStatus",
                user.onboardingStatus() == null
                    ? null
                    : user.onboardingStatus().name()
            )
            .claim(
                "onboardingStep",
                user.onboardingStep() == null
                    ? null
                    : user.onboardingStep().name()
            )
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiration))
            .signWith(signingKey)
            .compact();
    }

    public AuthenticatedUser parseUser(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();

        UUID utilisateurUuid =
            UUID.fromString(claims.getSubject());

        UUID boulangerieUuid =
            parseUuid(claims.get("boulangerieUuid"));

        String role =
            claims.get("role", String.class);

        Set<String> permissions =
            extractPermissions(claims.get("permissions"));

        OnboardingStatus onboardingStatus =
            parseOnboardingStatus(
                claims.get("onboardingStatus")
            );

        OnboardingStepCode onboardingStep =
            parseOnboardingStep(
                claims.get("onboardingStep")
            );

        return new AuthenticatedUser(
            utilisateurUuid,
            boulangerieUuid,
            role,
            permissions,
            onboardingStatus,
            onboardingStep
        );
    }

    private UUID parseUuid(Object value) {
        return value == null
            ? null
            : UUID.fromString(value.toString());
    }

    private Set<String> extractPermissions(Object value) {
        if (!(value instanceof List<?> list)) {
            return Set.of();
        }

        return list.stream()
            .map(Object::toString)
            .collect(Collectors.toUnmodifiableSet());
    }

    private OnboardingStatus parseOnboardingStatus(Object value) {
        if (value == null) {
            return null;
        }

        return OnboardingStatus.valueOf(value.toString());
    }

    private OnboardingStepCode parseOnboardingStep(Object value) {
        if (value == null) {
            return null;
        }

        return OnboardingStepCode.valueOf(value.toString());
    }
}
