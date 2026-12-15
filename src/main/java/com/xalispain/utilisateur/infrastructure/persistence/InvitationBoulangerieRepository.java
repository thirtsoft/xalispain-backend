package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.InvitationBoulangerie;
import com.xalispain.utilisateur.domain.model.StatutInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationBoulangerieRepository
    extends JpaRepository<InvitationBoulangerie, Long> {

    Optional<InvitationBoulangerie> findByUuid(UUID uuid);

    Optional<InvitationBoulangerie> findByToken(String token);

    List<InvitationBoulangerie> findAllByBoulangerieUuid(
        UUID boulangerieUuid
    );

    List<InvitationBoulangerie> findAllByBoulangerieUuidAndStatut(
        UUID boulangerieUuid,
        StatutInvitation statut
    );

    boolean existsByToken(String token);
}
