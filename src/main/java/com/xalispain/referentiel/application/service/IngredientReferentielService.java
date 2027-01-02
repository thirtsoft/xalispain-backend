package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.IngredientReferentielResponse;
import com.xalispain.referentiel.domain.model.IngredientReferentiel;
import com.xalispain.referentiel.infrastructure.persistence.IngredientReferentielRepository;
import com.xalispain.shared.persistence.RecordStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientReferentielService {

    private final IngredientReferentielRepository ingredientReferentielRepository;

    public List<IngredientReferentielResponse> listerIngredientReferentiel() {
        return ingredientReferentielRepository.findAll()
            .stream()
            .filter(ingredientReferentiel -> ingredientReferentiel.getRecordStatus() == RecordStatus.ACTIVE)
            .filter(IngredientReferentiel::isActif)
            .map(this::toResponse)
            .toList();
    }

    private IngredientReferentielResponse toResponse(IngredientReferentiel ingredientReferentiel) {
        return new IngredientReferentielResponse(
            ingredientReferentiel.getUuid(),
            ingredientReferentiel.getCode(),
            ingredientReferentiel.getNom(),
            ingredientReferentiel.isActif()
        );
    }
}
