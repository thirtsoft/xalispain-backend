package com.xalispain.utilisateur.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.security.SecurityConfig;
import com.xalispain.shared.web.error.GlobalExceptionHandler;
import com.xalispain.utilisateur.application.dto.CreerUtilisateurRequest;
import com.xalispain.utilisateur.application.dto.UtilisateurResponse;
import com.xalispain.utilisateur.application.service.UtilisateurService;
import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UtilisateurController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class UtilisateurControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UtilisateurService service;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @WithMockUser
    void shouldCreateUtilisateur() throws Exception {
        UUID u = UUID.randomUUID(), eu = UUID.randomUUID(), ru = UUID.randomUUID();
        CreerUtilisateurRequest req =
            new CreerUtilisateurRequest(
            eu,
            ru,
            "Diallo",
            "Aminata",
            "a@b.sn",
            "password123",
            ProviderAuthentification.LOCAL
        );
        when(service.creer(any(CreerUtilisateurRequest.class))).thenReturn(
            new UtilisateurResponse(
                u,
                eu,
                ru,
                "CAISSIER",
                "Diallo",
                "Aminata",
                "a@b.sn",
                ProviderAuthentification.LOCAL,
                RecordStatus.ACTIVE)
        );
        mockMvc.perform(post("/utilisateurs")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.boulangerieUuid").value(eu.toString()))
            .andExpect(jsonPath("$.roleCode").value("CAISSIER"));
    }
}
