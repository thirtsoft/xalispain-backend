package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.IngredientReferentiel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngredientReferentielRepository extends JpaRepository<IngredientReferentiel, Long> {

    Optional<IngredientReferentiel> findByUuid(UUID uuid);

    Optional<IngredientReferentiel> findByCode(String code);

    List<IngredientReferentiel> findAllByActifTrueOrderByNomAsc();

    boolean existsByCode(String code);

    boolean existsByCodeAndUuidNot(String code, UUID uuid);
}
