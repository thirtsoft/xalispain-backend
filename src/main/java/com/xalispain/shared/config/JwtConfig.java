package com.xalispain.shared.config;

import io.jsonwebtoken.security.Keys;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableConfigurationProperties({
    JwtProperties.class,
    GoogleAuthProperties.class
})
public class JwtConfig {

    @Bean
    SecretKey jwtSigningKey(JwtProperties properties) {
        String secret = properties.secret();

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                "La clé secrète JWT est obligatoire."
            );
        }

        byte[] secretBytes =
            secret.getBytes(StandardCharsets.UTF_8);

        if (secretBytes.length < 32) {
            throw new IllegalStateException(
                "La clé secrète JWT doit contenir au moins 32 octets."
            );
        }

        return Keys.hmacShaKeyFor(secretBytes);
    }
}
