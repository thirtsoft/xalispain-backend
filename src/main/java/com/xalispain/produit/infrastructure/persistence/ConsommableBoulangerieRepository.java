package com.xalispain.produit.infrastructure.persistence;

import com.xalispain.produit.domain.model.ConsommableBoulangerie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsommableBoulangerieRepository extends JpaRepository<ConsommableBoulangerie, Long> {

    Optional<ConsommableBoulangerie> findByUuid(UUID uuid);

    Optional<ConsommableBoulangerie>
    findByBoulangerieUuidAndConsommableReferentielUuid(
        UUID boulangerieUuid, UUID consommableReferentielUuid
    );

    List<ConsommableBoulangerie> findAllByBoulangerieUuidAndActifTrue(UUID boulangerieUuid);

    boolean existsByBoulangerieUuidAndConsommableReferentielUuid(
        UUID boulangerieUuid, UUID consommableReferentielUuid
    );
}
