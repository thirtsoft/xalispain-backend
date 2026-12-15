package com.xalispain.utilisateur.application.service;

import com.xalispain.utilisateur.application.dto.CreerUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.UtilisateurResponse;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository users;

    @Mock
    private PasswordEncoder encoder;

    private UtilisateurService service;

    @BeforeEach
    void setUp() {
        service = new UtilisateurService(users, encoder);
    }

    @Test
    void shouldCreateUtilisateur() {

        when(users.existsByEmailIgnoreCase("a@b.sn"))
            .thenReturn(false);

        when(encoder.encode("password123"))
            .thenReturn("encoded");

        Utilisateur utilisateur = new Utilisateur();

        UUID uuid = UUID.randomUUID();
        utilisateur.setUuid(uuid);
        utilisateur.setNom("Diallo");
        utilisateur.setPrenom("Aminata");
        utilisateur.setEmail("a@b.sn");
        utilisateur.setProviderAuthentification(
            ProviderAuthentification.LOCAL
        );

        when(users.save(any(Utilisateur.class)))
            .thenReturn(utilisateur);

        UtilisateurResponse out = service.creer(
            new CreerUtilisateurRequest(
                "Diallo",
                "Aminata",
                "a@b.sn",
                "password123",
                ProviderAuthentification.LOCAL
            )
        );

        assertThat(out.uuid()).isEqualTo(uuid);
        assertThat(out.nom()).isEqualTo("Diallo");
        assertThat(out.prenom()).isEqualTo("Aminata");
        assertThat(out.email()).isEqualTo("a@b.sn");
        assertThat(out.providerAuthentification())
            .isEqualTo(ProviderAuthentification.LOCAL);
    }
}
