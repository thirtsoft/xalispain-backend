package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;


public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByUuid(UUID uuid);

    Optional<Permission> findByCode(String code);

    boolean existsByCode(String code);
}
