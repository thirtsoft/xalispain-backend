package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.InvitationUtilisateur;
import com.xalispain.utilisateur.domain.model.StatutInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationUtilisateurRepository extends JpaRepository<InvitationUtilisateur, Long> {

    Optional<InvitationUtilisateur> findByUuid(UUID uuid);

    Optional<InvitationUtilisateur> findByTokenHash(String token);

    List<InvitationUtilisateur> findAllByBoulangerieUuid(
        UUID boulangerieUuid
    );

    List<InvitationUtilisateur> findAllByBoulangerieUuidAndStatut(
        UUID boulangerieUuid, StatutInvitation statut
    );

    boolean existsByTokenHash(String token);
}
