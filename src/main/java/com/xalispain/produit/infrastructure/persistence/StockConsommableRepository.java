package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.StockConsommable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockConsommableRepository extends JpaRepository<StockConsommable, Long> {

    Optional<StockConsommable> findByUuid(UUID uuid);

    Optional<StockConsommable> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    Optional<StockConsommable> findByBoulangerieUuidAndConsommableBoulangerieUuid(
        UUID boulangerieUuid, UUID consommableBoulangerieUuid
    );

    List<StockConsommable> findAllByBoulangerieUuidOrderByUuidAsc(
        UUID boulangerieUuid
    );

    boolean existsByBoulangerieUuidAndConsommableBoulangerieUuid(
        UUID boulangerieUuid, UUID consommableBoulangerieUuid
    );
}
