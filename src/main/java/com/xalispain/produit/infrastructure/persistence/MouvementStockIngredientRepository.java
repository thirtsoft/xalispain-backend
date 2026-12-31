package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.MouvementStockIngredient;
import com.xalispain.produit.domain.model.TypeMouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MouvementStockIngredientRepository extends JpaRepository<MouvementStockIngredient, Long> {

    Optional<MouvementStockIngredient> findByUuid(UUID uuid);

    Optional<MouvementStockIngredient> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    List<MouvementStockIngredient> findAllByBoulangerieUuidAndStockIngredientUuidOrderByDateMouvementDesc(
        UUID boulangerieUuid, UUID stockIngredientUuid
    );

    List<MouvementStockIngredient> findAllByBoulangerieUuidOrderByDateMouvementDesc(
        UUID boulangerieUuid
    );

    List<MouvementStockIngredient> findAllByBoulangerieUuidAndTypeOrderByDateMouvementDesc(
        UUID boulangerieUuid, TypeMouvementStock typeMouvementStock
    );

    List<MouvementStockIngredient> findAllByBoulangerieUuidAndReferenceUuid(
        UUID boulangerieUuid, UUID referenceUuid
    );
}
