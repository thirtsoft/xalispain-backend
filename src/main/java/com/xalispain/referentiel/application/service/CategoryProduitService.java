package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.CategoryProduitResponse;
import com.xalispain.referentiel.domain.model.CategoryProduit;
import com.xalispain.referentiel.infrastructure.persistence.CategoryProduitRepository;
import com.xalispain.shared.persistence.RecordStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryProduitService {

    private final CategoryProduitRepository categoryProduitRepository;

    public List<CategoryProduitResponse> listerCategoryProduits() {
        return categoryProduitRepository.findAll()
            .stream()
            .filter(categoryProduit -> categoryProduit.getRecordStatus() == RecordStatus.ACTIVE)
            .map(this::toResponse)
            .toList();
    }

    private CategoryProduitResponse toResponse(CategoryProduit categoryProduit) {
        return new CategoryProduitResponse(categoryProduit.getUuid(), categoryProduit.getCode(), categoryProduit.getLibelle());
    }
}
