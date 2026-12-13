package com.xalispain.boulangerie.web.controller;

import com.xalispain.boulangerie.application.dto.BoulangerieListResponse;
import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.dto.CreerBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ModifierBoulangerieRequest;
import com.xalispain.boulangerie.application.service.BoulangerieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/boulangeries")
@RequiredArgsConstructor
public class BoulangerieController {

    private final BoulangerieService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoulangerieResponse ajouter(@Valid @RequestBody CreerBoulangerieRequest request) {
        return service.ajouter(request);
    }

    @PutMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public BoulangerieResponse modifier(@PathVariable UUID uuid, @Valid @RequestBody ModifierBoulangerieRequest request) {
        return service.modifier(uuid, request);
    }

    @GetMapping("/{uuid}")
    @ResponseStatus(HttpStatus.OK)
    public BoulangerieResponse rechercher(@PathVariable UUID uuid) {
        return service.rechercher(uuid);
    }

    @GetMapping
    public Page<BoulangerieListResponse> rechercher(
        @RequestParam(required = false) String nom,
        @RequestParam(required = false) String raisonSociale,
        @RequestParam(required = false) UUID regionUuid,
        @PageableDefault(size = 20, sort = "nom")
        Pageable pageable
    ) {
        return service.rechercher(nom, raisonSociale, regionUuid, pageable);
    }
}
