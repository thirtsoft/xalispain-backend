package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.MouvementStockConsommable;
import com.xalispain.produit.domain.model.TypeMouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MouvementStockConsommableRepository extends JpaRepository<MouvementStockConsommable, Long> {

    Optional<MouvementStockConsommable> findByUuid(UUID uuid);

    Optional<MouvementStockConsommable> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    List<MouvementStockConsommable> findAllByBoulangerieUuidAndStockConsommableUuidOrderByDateMouvementDesc(
        UUID boulangerieUuid, UUID stockConsommableUuid
    );

    List<MouvementStockConsommable> findAllByBoulangerieUuidOrderByDateMouvementDesc(
        UUID boulangerieUuid
    );

    List<MouvementStockConsommable> findAllByBoulangerieUuidAndTypeOrderByDateMouvementDesc(
        UUID boulangerieUuid, TypeMouvementStock typeMouvementStock
    );

    List<MouvementStockConsommable> findAllByBoulangerieUuidAndReferenceUuid(
        UUID boulangerieUuid, UUID referenceUuid
    );
}
