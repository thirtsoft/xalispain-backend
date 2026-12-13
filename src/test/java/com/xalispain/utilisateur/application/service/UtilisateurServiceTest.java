package com.xalispain.utilisateur.application.service;

import com.xalispain.utilisateur.application.dto.CreerUtilisateurRequest;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import com.xalispain.utilisateur.domain.model.Role;
import com.xalispain.utilisateur.domain.model.Utilisateur;
import com.xalispain.utilisateur.infrastructure.persistence.RoleRepository;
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
    private RoleRepository roles;
    @Mock
    private PasswordEncoder encoder;
    private UtilisateurService service;

    @BeforeEach
    void setUp() {
        service = new UtilisateurService(users, roles, encoder);
    }

    @Test
    void shouldCreateUsingBoulangerieUuidNotRelation() {
        UUID eu = UUID.randomUUID(), ru = UUID.randomUUID();
        Role role = new Role();
        role.setCode("CAISSIER");
        when(users.existsByEmailIgnoreCase("a@b.sn")).thenReturn(false);
        when(roles.findByUuid(ru)).thenReturn(java.util.Optional.of(role));
        when(encoder.encode("password123")).thenReturn("encoded");
        Utilisateur u = new Utilisateur();
        u.setBoulangerieUuid(eu);
        u.setRole(role);
        u.setNom("Diallo");
        u.setPrenom("Aminata");
        u.setEmail("a@b.sn");
        u.setProviderAuthentification(ProviderAuthentification.LOCAL);
        when(users.save(any(Utilisateur.class))).thenReturn(u);
        var out = service.creer(new CreerUtilisateurRequest(
            eu,
            ru,
            "Diallo",
            "Aminata",
            "a@b.sn",
            "password123",
            ProviderAuthentification.LOCAL));
        assertThat(out.boulangerieUuid()).isEqualTo(eu);
        assertThat(out.roleCode()).isEqualTo("CAISSIER");
    }
}
