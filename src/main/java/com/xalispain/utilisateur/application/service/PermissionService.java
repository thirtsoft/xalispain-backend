package com.xalispain.utilisateur.application.service;


import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.utilisateur.application.dto.CreerPermissionRequest;
import com.xalispain.utilisateur.application.dto.ModifierPermissionRequest;
import com.xalispain.utilisateur.application.dto.PermissionResponse;
import com.xalispain.utilisateur.domain.model.Permission;
import com.xalispain.utilisateur.infrastructure.persistence.PermissionRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
public class PermissionService {

    private final PermissionRepository repository;

    public PermissionService(PermissionRepository repository) {
        this.repository = repository;
    }

    public PermissionResponse creer(CreerPermissionRequest r) {
        String c = r.code().trim().toUpperCase(Locale.ROOT);
        if (repository.existsByCode(c)) {
            throw new BusinessException(ErrorCode.CONFLICT, c);
        }
        Permission e = new Permission();
        e.setCode(c);
        e.setLibelle(r.libelle().trim());
        e.setRecordStatus(RecordStatus.ACTIVE);
        return toResponse(repository.save(e));
    }

    public PermissionResponse modifier(UUID u, ModifierPermissionRequest r) {
        Permission e = find(u);
        e.setLibelle(r.libelle().trim());
        return toResponse(e);
    }

    public PermissionResponse rechercherParUuid(UUID u) {
        return toResponse(find(u));
    }

    public void desactiver(UUID u) {
        find(u).setRecordStatus(RecordStatus.INACTIVE);
    }

    private Permission find(UUID u) {
        return repository.findByUuid(u).orElseThrow(() -> new ResourceNotFoundException("Permission introuvable."));
    }

    private PermissionResponse toResponse(Permission e) {
        return new PermissionResponse(e.getUuid(), e.getCode(), e.getLibelle(), e.getRecordStatus());
    }
}
