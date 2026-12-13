package com.xalispain.boulangerie;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xalispain.boulangerie.application.dto.ModifierParametresBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ParametresBoulangerieResponse;
import com.xalispain.boulangerie.application.service.ParametresBoulangerieService;
import com.xalispain.boulangerie.web.controller.ParametresBoulangerieController;
import com.xalispain.shared.security.JwtAuthenticationFilter;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.security.SecurityConfig;
import com.xalispain.shared.web.error.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParametresBoulangerieController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class ParametresBoulangerieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ParametresBoulangerieService service;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void afficherShouldReturnOk() throws Exception {
        UUID uuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        ParametresBoulangerieResponse response =
            new ParametresBoulangerieResponse(
                uuid,
                boulangerieUuid,
                LocalTime.of(5, 0),
                LocalTime.of(22, 0),
                LocalTime.of(18, 0),
                LocalTime.of(20, 0),
                new BigDecimal("75.00"),
                new BigDecimal("5000.00"),
                2,
                true,
                false,
                false,
                true
            );

        when(service.afficher()).thenReturn(response);

        mockMvc.perform(get("/boulangeries/parametres"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuid").value(uuid.toString()))
            .andExpect(jsonPath("$.boulangerieUuid").value(boulangerieUuid.toString()))
            .andExpect(jsonPath("$.nbCaissesPhysiques").value(2))
            .andExpect(jsonPath("$.moduleLivreursActif").value(true))
            .andExpect(jsonPath("$.moduleConsommablesActif").value(true));

        verify(service).afficher();
    }

    @Test
    void modifierShouldReturnOk() throws Exception {
        ModifierParametresBoulangerieRequest request =
            new ModifierParametresBoulangerieRequest(
                LocalTime.of(5, 0),
                LocalTime.of(22, 0),
                LocalTime.of(18, 0),
                LocalTime.of(20, 0),
                new BigDecimal("75.00"),
                new BigDecimal("5000.00"),
                2,
                true,
                false,
                false,
                true
            );

        UUID uuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        ParametresBoulangerieResponse response =
            new ParametresBoulangerieResponse(
                uuid,
                boulangerieUuid,
                LocalTime.of(5, 0),
                LocalTime.of(22, 0),
                LocalTime.of(18, 0),
                LocalTime.of(20, 0),
                new BigDecimal("75.00"),
                new BigDecimal("5000.00"),
                2,
                true,
                false,
                false,
                true
            );

        when(service.modifier(any(ModifierParametresBoulangerieRequest.class)))
            .thenReturn(response);

        mockMvc.perform(put("/boulangeries/parametres")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uuid").value(uuid.toString()))
            .andExpect(jsonPath("$.nbCaissesPhysiques").value(2))
            .andExpect(jsonPath("$.moduleLivreursActif").value(true));

        verify(service).modifier(any(ModifierParametresBoulangerieRequest.class));
    }
}
