package com.xalispain.utilisateur.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.security.JwtService;
import com.xalispain.shared.security.SecurityConfig;
import com.xalispain.shared.web.error.GlobalExceptionHandler;
import com.xalispain.utilisateur.application.dto.CreerRoleRequest;
import com.xalispain.utilisateur.application.dto.RoleResponse;
import com.xalispain.utilisateur.application.service.RoleService;
import com.xalispain.utilisateur.domain.model.TypeRole;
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

@WebMvcTest(RoleController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class RoleControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private RoleService service;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @WithMockUser
    void shouldCreateRole() throws Exception {
        UUID u = UUID.randomUUID();
        when(service.creer(any(CreerRoleRequest.class))).thenReturn(
            new RoleResponse(
                u,
                "BOULANGER",
                "Boulanger",
                TypeRole.ADMIN_BOULANGERIE,
                RecordStatus.ACTIVE)
        );
        mockMvc.perform(post("/roles")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                new CreerRoleRequest(
                    "BOULANGER",
                    "Boulanger",
                    TypeRole.ADMIN_BOULANGERIE)))
        ).andExpect(status().isCreated())
            .andExpect(jsonPath("$.code")
                .value("BOULANGER"));
    }
}
