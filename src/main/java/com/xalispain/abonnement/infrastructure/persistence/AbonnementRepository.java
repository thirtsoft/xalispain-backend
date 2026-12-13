package com.xalispain.abonnement.infrastructure.persistence;

import com.xalispain.abonnement.domain.model.Abonnement;
import com.xalispain.abonnement.domain.model.StatutAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {

    Optional<Abonnement> findByUuid(UUID uuid);

    boolean existsByBoulangerieUuidAndStatutAbonnementIn(
        UUID boulangerieUuid, Collection<StatutAbonnement> statuts
    );

    Optional<Abonnement> findFirstByBoulangerieUuidAndStatutAbonnementInOrderByDateDebutDesc(
        UUID boulangerieUuid, Collection<StatutAbonnement> statuts
    );

    boolean existsByBoulangerieUuidAndPlanAbonnementUuid(UUID boulangerieUuid, UUID planUuid);
}
