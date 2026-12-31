package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.IngredientBoulangerie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngredientBoulangerieRepository extends JpaRepository<IngredientBoulangerie, Long> {

    Optional<IngredientBoulangerie> findByUuid(UUID uuid);

    Optional<IngredientBoulangerie>
    findByBoulangerieUuidAndIngredientReferentielUuid(
        UUID boulangerieUuid,
        UUID ingredientReferentielUuid
    );

    List<IngredientBoulangerie> findAllByBoulangerieUuidAndActifTrue(UUID boulangerieUuid);

    boolean existsByBoulangerieUuidAndIngredientReferentielUuid(
        UUID boulangerieUuid, UUID ingredientReferentielUuid
    );
}
