package com.xalispain.utilisateur.application.auth;

import com.xalispain.utilisateur.application.auth.dto.GoogleLoginRequest;
import com.xalispain.utilisateur.application.auth.dto.InscriptionResponse;
import com.xalispain.utilisateur.application.auth.dto.InscrireUtilisateurRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginRequest;
import com.xalispain.utilisateur.application.auth.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthentificationController {

    private final AuthentificationService service;

    public AuthentificationController(AuthentificationService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<InscriptionResponse> inscrire(@Valid @RequestBody InscrireUtilisateurRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.inscrire(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(service.login(request));
    }

    @PostMapping("/google")
    public ResponseEntity<LoginResponse> loginAvecGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return ResponseEntity.ok(service.loginAvecGoogle(request));
    }

    @PostMapping("/refresh-session")
    public ResponseEntity<LoginResponse> actualiserSession() {
        return ResponseEntity.ok(service.actualiserSession());
    }
}
