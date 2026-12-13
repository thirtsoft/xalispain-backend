package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.utilisateur.application.dto.AjouterPermissionRoleRequest;
import com.xalispain.utilisateur.application.dto.RolePermissionResponse;
import com.xalispain.utilisateur.domain.model.Permission;
import com.xalispain.utilisateur.domain.model.Role;
import com.xalispain.utilisateur.domain.model.RolePermission;
import com.xalispain.utilisateur.infrastructure.persistence.PermissionRepository;
import com.xalispain.utilisateur.infrastructure.persistence.RolePermissionRepository;
import com.xalispain.utilisateur.infrastructure.persistence.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RolePermissionService {

    private final RoleRepository roles;
    private final PermissionRepository permissions;
    private final RolePermissionRepository rolePermissions;

    public RolePermissionService(
        RoleRepository roles,
        PermissionRepository permissions,
        RolePermissionRepository rolePermissions) {
        this.roles = roles;
        this.permissions = permissions;
        this.rolePermissions = rolePermissions;
    }

    @Transactional
    public RolePermissionResponse ajouter(
        UUID ru,
        AjouterPermissionRoleRequest r) {
        Role role = findRole(ru);

        Permission permission = permissions
            .findByUuid(r.permissionUuid())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Permission introuvable."));

        if (rolePermissions.existsByRoleUuidAndPermissionUuid(
            ru,
            r.permissionUuid())) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "existing role");
        }

        RolePermission rolePermission = new RolePermission();
        rolePermission.setRole(role);
        rolePermission.setPermission(permission);
        rolePermission.setRecordStatus(RecordStatus.ACTIVE);

        return toResponse(rolePermissions.save(rolePermission));
    }

    public List<RolePermissionResponse> rechercherPermissions(UUID ru) {
        findRole(ru);

        return rolePermissions.findAllByRoleUuid(ru)
            .stream()
            .filter(rolePermission ->
                rolePermission.getRecordStatus() == RecordStatus.ACTIVE)
            .map(this::toResponse)
            .toList();
    }

    public void retirer(UUID ru, UUID pu) {
        RolePermission rolePermission = rolePermissions
            .findByRoleUuidAndPermissionUuid(ru, pu)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Association rôle-permission introuvable."));

        rolePermission.setRecordStatus(RecordStatus.INACTIVE);
    }

    private Role findRole(UUID uuid) {
        return roles.findByUuid(uuid)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Rôle introuvable."));
    }

    private RolePermissionResponse toResponse(RolePermission rolePermission) {
        return new RolePermissionResponse(
            rolePermission.getRole().getUuid(),
            rolePermission.getRole().getCode(),
            rolePermission.getPermission().getUuid(),
            rolePermission.getPermission().getCode(),
            rolePermission.getPermission().getLibelle());
    }
}
