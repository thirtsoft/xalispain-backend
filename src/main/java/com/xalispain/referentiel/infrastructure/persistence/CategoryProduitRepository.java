package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.CategoryProduit;
import com.xalispain.shared.persistence.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryProduitRepository extends JpaRepository<CategoryProduit, UUID> {

    Optional<CategoryProduit> findByUuid(UUID uuid);

    Optional<CategoryProduit> findByCode(String code);

    Optional<CategoryProduit> findByCodeAndRecordStatus(
        String code, RecordStatus recordStatus
    );

    List<CategoryProduit> findAllByRecordStatusOrderByIdAsc(
        RecordStatus recordStatus
    );

    boolean existsByCode(String code);
}
