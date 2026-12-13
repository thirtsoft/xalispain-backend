package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.Region;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegionRepository extends JpaRepository<Region, Long> {

    Optional<Region> findByUuid(UUID uuid);

    boolean existsByUuid(UUID uuid);

    List<Region> findAllByPaysUuidOrderByNomAsc(UUID paysUuid);
}
