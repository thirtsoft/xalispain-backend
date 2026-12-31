package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.ConsommableReferentiel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsommableReferentielRepository extends JpaRepository<ConsommableReferentiel, Long> {

    Optional<ConsommableReferentiel> findByUuid(UUID uuid);

    Optional<ConsommableReferentiel> findByCode(String code);

    List<ConsommableReferentiel> findAllByActifTrueOrderByNomAsc();

    boolean existsByCode(String code);

    boolean existsByCodeAndUuidNot(String code, UUID uuid);
}
