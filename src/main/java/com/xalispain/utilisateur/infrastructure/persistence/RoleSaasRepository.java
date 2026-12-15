package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.RoleSaas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleSaasRepository extends JpaRepository<RoleSaas, Long> {

    Optional<RoleSaas> findByUuid(UUID uuid);

    Optional<RoleSaas> findByCode(String code);

    List<RoleSaas> findAllBySysteme(boolean systeme);

    boolean existsByCode(String code);
}
