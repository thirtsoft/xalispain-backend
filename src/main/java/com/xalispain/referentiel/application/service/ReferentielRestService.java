package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.infrastructure.persistence.DeviseRepository;
import com.xalispain.referentiel.infrastructure.persistence.PaysRepository;
import com.xalispain.referentiel.infrastructure.persistence.RegionRepository;
import com.xalispain.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReferentielRestService {

    private final PaysRepository paysRepository;
    private final RegionRepository regionRepository;
    private final DeviseRepository deviseRepository;

    public void verifierPaysExiste(UUID paysUuid) {
        if (!paysRepository.existsByUuid(paysUuid)) {
            throw new ResourceNotFoundException(
                "Pays introuvable : " + paysUuid
            );
        }
    }

    public void verifierRegionExiste(UUID regionUuid) {
        if (!regionRepository.existsByUuid(regionUuid)) {
            throw new ResourceNotFoundException(
                "Région introuvable : " + regionUuid
            );
        }
    }

    public String recupererRegionLibelle(UUID regionUuid) {
        return regionRepository.findByUuid(regionUuid).orElseThrow(() ->
            new ResourceNotFoundException(
                "Region introuvable : " + regionUuid
            )
        ).getNom();
    }

    public void verifierDeviseExiste(UUID deviseUuid) {
        if (!deviseRepository.existsByUuid(deviseUuid)) {
            throw new ResourceNotFoundException(
                "Devise introuvable : " + deviseUuid
            );
        }
    }

    public String recupererDeviseLibelle(UUID deviseUuid) {
        return deviseRepository.findByUuid(deviseUuid).orElseThrow(() ->
            new ResourceNotFoundException(
                "Pays introuvable : " + deviseUuid
            )
        ).getNom();
    }
}
