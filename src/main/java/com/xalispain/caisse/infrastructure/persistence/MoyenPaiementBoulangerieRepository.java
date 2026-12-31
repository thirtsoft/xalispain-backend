package com.xalispain.caisse.infrastructure.persistence;

import com.xalispain.caisse.domain.model.MoyenPaiementBoulangerie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MoyenPaiementBoulangerieRepository extends JpaRepository<MoyenPaiementBoulangerie, Long> {

    Optional<MoyenPaiementBoulangerie> findByBoulangerieUuidAndMoyenPaiementUuid(
        UUID boulangerieUuid, UUID moyenPaiementUuid
    );

    List<MoyenPaiementBoulangerie> findAllByBoulangerieUuidAndActifTrue(
        UUID boulangerieUuid
    );

    List<MoyenPaiementBoulangerie> findAllByBoulangerieUuid(UUID boulangerieUuid);

    boolean existsByBoulangerieUuidAndMoyenPaiementUuid(
        UUID boulangerieUuid, UUID moyenPaiementUuid
    );
}
