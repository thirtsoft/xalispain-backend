package com.xalispain.boulangerie.infrastructure.persistence;

import com.xalispain.boulangerie.domain.model.Boulangerie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface BoulangerieRepository extends JpaRepository<Boulangerie, Long> {

    Optional<Boulangerie> findByUuid(UUID uuid);

    @Query("""
        SELECT b
        FROM Boulangerie b
        WHERE (:nom IS NULL OR LOWER(b.nom) LIKE LOWER(CONCAT('%', :nom, '%')))
          AND (:raisonSociale IS NULL OR
               LOWER(b.raisonSociale) LIKE LOWER(CONCAT('%', :raisonSociale, '%')))
          AND (:regionUuid IS NULL OR b.regionUuid = :regionUuid)
        ORDER BY b.nom ASC
        """)
    Page<Boulangerie> rechercher(
        @Param("nom") String nom,
        @Param("raisonSociale") String raisonSociale,
        @Param("regionUuid") UUID regionUuid,
        Pageable pageable
    );
}
