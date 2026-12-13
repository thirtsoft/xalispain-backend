package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.RegionResponse;
import com.xalispain.referentiel.domain.model.Region;
import com.xalispain.referentiel.infrastructure.persistence.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegionService {

    private final RegionRepository regionRepository;

    public List<RegionResponse> listerRegionsParPays(UUID paysUuid) {
        return regionRepository.findAllByPaysUuidOrderByNomAsc(paysUuid)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private RegionResponse toResponse(Region region) {
        return new RegionResponse(region.getUuid(), region.getNom(), region.getCode(), region.getPaysUuid());
    }
}
