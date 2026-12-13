package com.xalispain.boulangerie.web.controller;

import com.xalispain.boulangerie.application.dto.ModifierParametresBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ParametresBoulangerieResponse;
import com.xalispain.boulangerie.application.service.ParametresBoulangerieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/boulangeries/parametres")
@RequiredArgsConstructor
public class ParametresBoulangerieController {

    private final ParametresBoulangerieService service;

    @GetMapping
    public ParametresBoulangerieResponse afficher() {
        return service.afficher();
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public ParametresBoulangerieResponse modifier(@Valid @RequestBody ModifierParametresBoulangerieRequest request) {
        return service.modifier(request);
    }
}
