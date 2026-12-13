package com.xalispain.boulangerie.infrastructure.persistence;

import com.xalispain.boulangerie.domain.model.ParametresBoulangerie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParametresBoulangerieRepository extends JpaRepository<ParametresBoulangerie, Long> {

    Optional<ParametresBoulangerie> findByUuid(UUID uuid);

    Optional<ParametresBoulangerie> findByBoulangerieUuid(UUID boulangerieUuid);
}
