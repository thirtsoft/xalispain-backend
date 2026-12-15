package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.RoleBoulangerie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleBoulangerieRepository extends JpaRepository<RoleBoulangerie, Long> {

    Optional<RoleBoulangerie> findByUuid(UUID uuid);

    Optional<RoleBoulangerie> findByBoulangerieUuidAndCode(
        UUID boulangerieUuid, String code
    );

    List<RoleBoulangerie> findAllByBoulangerieUuid(UUID boulangerieUuid);

    List<RoleBoulangerie> findAllByBoulangerieUuidAndSysteme(
        UUID boulangerieUuid, boolean systeme
    );

    boolean existsByBoulangerieUuidAndCode(
        UUID boulangerieUuid, String code
    );
}
