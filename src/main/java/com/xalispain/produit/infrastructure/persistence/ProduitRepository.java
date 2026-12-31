package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Optional<Produit> findByUuid(UUID uuid);

    Optional<Produit> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    Optional<Produit> findByBoulangerieUuidAndCode(
        UUID boulangerieUuid, String code
    );

    List<Produit> findAllByBoulangerieUuidOrderByNomAsc(
        UUID boulangerieUuid
    );

    List<Produit> findAllByBoulangerieUuidAndActifTrueOrderByNomAsc(
        UUID boulangerieUuid
    );

    boolean existsByBoulangerieUuidAndCode(
        UUID boulangerieUuid, String code
    );

    boolean existsByBoulangerieUuidAndCodeAndUuidNot(
        UUID boulangerieUuid, String code, UUID uuid
    );
}
