package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.MembreSaas;
import com.xalispain.utilisateur.domain.model.RoleSaas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembreSaasRepository extends JpaRepository<MembreSaas, Long> {

    Optional<MembreSaas> findByUuid(UUID uuid);

    Optional<MembreSaas> findByUtilisateurUuid(UUID utilisateurUuid);

    List<MembreSaas> findAllByRole(RoleSaas role);

    List<MembreSaas> findAllByActif(boolean actif);

    boolean existsByUtilisateurUuid(UUID utilisateurUuid);
}
