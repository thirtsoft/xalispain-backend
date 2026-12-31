package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.StockIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockIngredientRepository extends JpaRepository<StockIngredient, Long> {

    Optional<StockIngredient> findByUuid(UUID uuid);

    Optional<StockIngredient> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    Optional<StockIngredient> findByBoulangerieUuidAndIngredientBoulangerieUuid(
        UUID boulangerieUuid, UUID ingredientBoulangerieUuid
    );

    List<StockIngredient> findAllByBoulangerieUuidOrderByUuidAsc(
        UUID boulangerieUuid
    );

    boolean existsByBoulangerieUuidAndIngredientBoulangerieUuid(
        UUID boulangerieUuid, UUID ingredientBoulangerieUuid
    );
}
