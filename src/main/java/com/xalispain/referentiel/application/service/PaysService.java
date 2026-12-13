package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.PaysResponse;
import com.xalispain.referentiel.domain.model.Pays;
import com.xalispain.referentiel.infrastructure.persistence.PaysRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaysService {

    private final PaysRepository paysRepository;

    public List<PaysResponse> listerPays() {
        return paysRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private PaysResponse toResponse(Pays pays) {
        return new PaysResponse(pays.getUuid(), pays.getNom(), pays.getCode());
    }
}
