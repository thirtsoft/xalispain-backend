package com.xalispain.utilisateur.infrastructure.persistence;

import com.xalispain.utilisateur.domain.model.RoleAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoleActionRepository extends JpaRepository<RoleAction, Long> {

    List<RoleAction> findAllByRoleBoulangerieUuid(UUID roleBoulangerieUuid);

    List<RoleAction> findAllByRoleSaasUuid(UUID roleSaasUuid);

    List<RoleAction> findAllByActionUuid(UUID actionUuid);

    boolean existsByRoleBoulangerieUuidAndActionUuid(
        UUID roleBoulangerieUuid, UUID actionUuid
    );

    boolean existsByRoleSaasUuidAndActionUuid(
        UUID roleSaasUuid, UUID actionUuid
    );

    void deleteByRoleBoulangerieUuid(UUID roleBoulangerieUuid);

    void deleteByRoleSaasUuid(UUID roleSaasUuid);
}
