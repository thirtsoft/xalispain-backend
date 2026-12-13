package com.xalispain.boulangerie;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.xalispain.boulangerie.application.dto.BoulangerieListResponse;
import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.dto.CreerBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ModifierBoulangerieRequest;
import com.xalispain.boulangerie.application.service.BoulangerieService;
import com.xalispain.boulangerie.web.controller.BoulangerieController;
import com.xalispain.shared.security.JwtAuthenticationFilter;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.security.SecurityConfig;
import com.xalispain.shared.web.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BoulangerieController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class BoulangerieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BoulangerieService service;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void ajouterShouldReturnCreated() throws Exception {
        UUID uuid = UUID.randomUUID();

        CreerBoulangerieRequest request = new CreerBoulangerieRequest(
            "Boulangerie Test",
            "Boulangerie Test SARL",
            "123456789",
            "RC123456",
            "771234567",
            "contact@test.sn",
            "Dakar",
            "Dakar",
            uuid,
            uuid,
            uuid,
            new BigDecimal("18.00")
        );

        BoulangerieResponse response = new BoulangerieResponse(
            uuid,
            "Boulangerie Test",
            "Boulangerie Test SARL",
            "123456789",
            "RC123456",
            "771234567",
            "contact@test.sn",
            "Dakar",
            "Dakar",
            uuid,
            uuid,
            uuid,
            new BigDecimal("18.00")
        );

        when(service.ajouter(any(CreerBoulangerieRequest.class))).thenReturn(response);

        mockMvc.perform(post("/boulangeries")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.uuid").value(uuid.toString()))
            .andExpect(jsonPath("$.nom").value("Boulangerie Test"));

        verify(service).ajouter(any(CreerBoulangerieRequest.class));
    }

    @Test
    void modifierShouldReturnOk() throws Exception {
        UUID uuid = UUID.randomUUID();

        ModifierBoulangerieRequest request = new ModifierBoulangerieRequest(
            "Boulangerie Modifiée",
            "Boulangerie Modifiée SARL",
            "987654321",
            "RC654321",
            "778765432",
            "contact@modifiee.sn",
            "Plateau",
            "Dakar",
            uuid,
            uuid,
            uuid,
            new BigDecimal("18.00")
        );

        BoulangerieResponse response = new BoulangerieResponse(
            uuid,
            "Boulangerie Modifiée",
            "Boulangerie Modifiée SARL",
            "987654321",
            "RC654321",
            "778765432",
            "contact@modifiee.sn",
            "Plateau",
            "Dakar",
            uuid,
            uuid,
            uuid,
            new BigDecimal("18.00")
        );

        when(service.modifier(eq(uuid), any(ModifierBoulangerieRequest.class))).thenReturn(response);

        mockMvc.perform(put("/boulangeries/{uuid}", uuid)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuid").value(uuid.toString()))
            .andExpect(jsonPath("$.nom").value("Boulangerie Modifiée"));

        verify(service).modifier(eq(uuid), any(ModifierBoulangerieRequest.class));
    }

    @Test
    void rechercherShouldReturnOk() throws Exception {
        UUID uuid = UUID.randomUUID();

        BoulangerieResponse response = new BoulangerieResponse(
            uuid,
            "Boulangerie Test",
            "Boulangerie Test SARL",
            "123456789",
            "RC123456",
            "771234567",
            "contact@test.sn",
            "Dakar",
            "Dakar",
            uuid,
            uuid,
            uuid,
            new BigDecimal("18.00")
        );

        when(service.rechercher(uuid)).thenReturn(response);

        mockMvc.perform(get("/boulangeries/{uuid}", uuid))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuid").value(uuid.toString()))
            .andExpect(jsonPath("$.nom").value("Boulangerie Test"));

        verify(service).rechercher(uuid);
    }

    @Test
    void rechercherAvecFiltresShouldReturnPage() throws Exception {
        UUID regionUuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        BoulangerieListResponse response = new BoulangerieListResponse(
            boulangerieUuid,
            "Boulangerie Test",
            "Boulangerie Test SARL",
            "771234567",
            "contact@test.sn",
            "Dakar",
            "Dakar",
            "Franc CFA BCEAO",
            new BigDecimal("18.00")
        );

        when(service.rechercher(
            eq("Test"),
            eq("SARL"),
            eq(regionUuid),
            any()
        )).thenReturn(new PageImpl<>(
            List.of(response),
            PageRequest.of(0, 20, Sort.by("nom")),
            1
        ));

        mockMvc.perform(get("/boulangeries")
                .param("nom", "Test")
                .param("raisonSociale", "SARL")
                .param("regionUuid", regionUuid.toString())
                .param("page", "0")
                .param("size", "20")
                .param("sort", "nom"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].uuid").value(boulangerieUuid.toString()))
            .andExpect(jsonPath("$.content[0].nom").value("Boulangerie Test"))
            .andExpect(jsonPath("$.totalElements").value(1));

        verify(service).rechercher(
            eq("Test"),
            eq("SARL"),
            eq(regionUuid),
            any()
        );
    }

    @Test
    void rechercherSansFiltresShouldReturnPage() throws Exception {
        when(service.rechercher(
            eq(null),
            eq(null),
            eq(null),
            any()
        )).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/boulangeries"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(0));

        verify(service).rechercher(
            eq(null),
            eq(null),
            eq(null),
            any()
        );
    }
}
