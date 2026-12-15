package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.MembreBoulangerie;
import com.xalispain.utilisateur.domain.model.StatutMembre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembreBoulangerieRepository extends JpaRepository<MembreBoulangerie, Long> {

    Optional<MembreBoulangerie> findByUuid(UUID uuid);

    Optional<MembreBoulangerie> findByUtilisateurUuidAndBoulangerieUuid(
        UUID utilisateurUuid, UUID boulangerieUuid
    );

    List<MembreBoulangerie> findAllByUtilisateurUuid(UUID utilisateurUuid);

    List<MembreBoulangerie> findAllByUtilisateurUuidAndStatut(
        UUID utilisateurUuid, StatutMembre statut
    );

    List<MembreBoulangerie> findAllByBoulangerieUuid(UUID boulangerieUuid);

    List<MembreBoulangerie> findAllByBoulangerieUuidAndStatut(
        UUID boulangerieUuid, StatutMembre statut
    );

    boolean existsByUtilisateurUuidAndBoulangerieUuid(
        UUID utilisateurUuid, UUID boulangerieUuid
    );

    boolean existsByUtilisateurUuidAndBoulangerieUuidAndStatut(
        UUID utilisateurUuid, UUID boulangerieUuid, StatutMembre statut
    );
}
