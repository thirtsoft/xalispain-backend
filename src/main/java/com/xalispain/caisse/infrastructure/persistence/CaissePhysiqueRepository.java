package com.xalispain.caisse.infrastructure.persistence;

import com.xalispain.caisse.domain.model.CaissePhysique;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CaissePhysiqueRepository extends JpaRepository<CaissePhysique, Long> {

    Optional<CaissePhysique> findByBoulangerieUuidAndUuid(
        UUID boulangerieUuid, UUID uuid
    );

    Optional<CaissePhysique> findByBoulangerieUuidAndCode(
        UUID boulangerieUuid, String code
    );

    Optional<CaissePhysique> findByBoulangerieUuidAndPrincipaleTrue(
        UUID boulangerieUuid
    );

    List<CaissePhysique> findAllByBoulangerieUuidAndActiveTrueOrderByNomAsc(
        UUID boulangerieUuid
    );

    List<CaissePhysique> findAllByBoulangerieUuidOrderByNomAsc(
        UUID boulangerieUuid
    );

    boolean existsByBoulangerieUuidAndCode(UUID boulangerieUuid, String code);
}
