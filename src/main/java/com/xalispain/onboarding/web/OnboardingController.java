package com.xalispain.onboarding.web;

import com.xalispain.onboarding.application.dto.OnboardingBoulangerieRequest;
import com.xalispain.onboarding.application.dto.OnboardingPlanRequest;
import com.xalispain.onboarding.application.dto.OnboardingRecapitulatifResponse;
import com.xalispain.onboarding.application.dto.OnboardingResponse;
import com.xalispain.onboarding.application.dto.OnboardingRoleRequest;
import com.xalispain.onboarding.application.service.OnboardingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/onboarding")
@Validated
public class OnboardingController {

    private final OnboardingService service;

    public OnboardingController(OnboardingService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public ResponseEntity<OnboardingResponse> rechercherPourUtilisateurConnecte() {
        return ResponseEntity.ok(service.rechercherPourUtilisateurConnecte());
    }

    @PutMapping("/role")
    public ResponseEntity<OnboardingResponse> choisirRole(@Valid @RequestBody OnboardingRoleRequest request) {
        return ResponseEntity.ok(service.choisirRole(request));
    }

    @PutMapping("/boulangerie")
    public ResponseEntity<OnboardingResponse> renseignerBoulangerie(@Valid @RequestBody OnboardingBoulangerieRequest request) {
        return ResponseEntity.ok(service.renseignerBoulangerie(request));
    }

    @PutMapping("/plan")
    public ResponseEntity<OnboardingResponse> choisirPlan(@Valid @RequestBody OnboardingPlanRequest request) {
        return ResponseEntity.ok(service.choisirPlan(request));
    }

    @GetMapping("/recapitulatif")
    public ResponseEntity<OnboardingRecapitulatifResponse> rechercherRecapitulatif() {
        return ResponseEntity.ok(service.rechercherRecapitulatif());
    }

    @PostMapping("/terminer")
    public ResponseEntity<OnboardingResponse> finaliserOnboarding() {
        return ResponseEntity.ok(service.finaliserOnboarding());
    }


}
