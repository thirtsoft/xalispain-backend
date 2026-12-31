package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.Pays;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaysRepository extends JpaRepository<Pays, Long> {

    Optional<Pays> findByUuid(UUID uuid);

    Optional<Pays> findByCode(String code);

    boolean existsByUuid(UUID uuid);
}
