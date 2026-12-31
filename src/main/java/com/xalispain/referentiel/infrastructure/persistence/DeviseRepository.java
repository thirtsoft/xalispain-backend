package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.Devise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DeviseRepository extends JpaRepository<Devise, Long> {

    Optional<Devise> findByUuid(UUID uuid);

    Optional<Devise> findByCode(String code);

    boolean existsByUuid(UUID uuid);
}
