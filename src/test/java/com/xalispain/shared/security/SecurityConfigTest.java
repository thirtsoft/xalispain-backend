package com.xalispain.shared.security;

import com.xalispain.shared.config.JwtConfig;
import com.xalispain.shared.config.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    classes = {
        SecurityConfig.class,
        JwtConfig.class,
        JwtService.class
    }
)
@ActiveProfiles("test")
class SecurityConfigTest {

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void doitChargerLaConfigurationDeSecurite() {
        assertThat(securityFilterChain).isNotNull();
    }

    @Test
    void doitChargerLeFiltreJwt() {
        assertThat(jwtAuthenticationFilter).isNotNull();
    }

    @Test
    void doitChargerLeServiceJwt() {
        assertThat(jwtService).isNotNull();
    }

    @Test
    void doitChargerLesProprietesJwt() {
        assertThat(jwtProperties).isNotNull();
        assertThat(jwtProperties.secret()).isNotBlank();
        assertThat(jwtProperties.expiration()).isNotNull();
    }

    @Test
    void doitChargerLePasswordEncoder() {
        assertThat(passwordEncoder).isNotNull();
    }
}
