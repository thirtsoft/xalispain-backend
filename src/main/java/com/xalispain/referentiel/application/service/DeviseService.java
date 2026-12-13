package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.DeviseResponse;
import com.xalispain.referentiel.domain.model.Devise;
import com.xalispain.referentiel.infrastructure.persistence.DeviseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeviseService {

    private final DeviseRepository deviseRepository;

    public List<DeviseResponse> listerDevises() {
        return deviseRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private DeviseResponse toResponse(Devise devise) {
        return new DeviseResponse(
            devise.getUuid(),
            devise.getCode(),
            devise.getNom(),
            devise.getSymbole(),
            devise.getNombreDecimales()
        );
    }
}
