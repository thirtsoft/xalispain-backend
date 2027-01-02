package com.xalispain.referentiel.application.service;

import com.xalispain.referentiel.application.dto.MoyenPaiementResponse;
import com.xalispain.referentiel.domain.model.MoyenPaiement;
import com.xalispain.referentiel.infrastructure.persistence.MoyenPaiementRepository;
import com.xalispain.shared.persistence.RecordStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MoyenPaiementService {

    private final MoyenPaiementRepository moyenPaiementRepository;

    public List<MoyenPaiementResponse> listerMoyenPaiements() {
        return moyenPaiementRepository.findAll()
            .stream()
            .filter(moyenPaiement -> moyenPaiement.getRecordStatus() == RecordStatus.ACTIVE)
            .map(this::toResponse)
            .toList();
    }

    private MoyenPaiementResponse toResponse(MoyenPaiement moyenPaiement) {
        return new MoyenPaiementResponse(moyenPaiement.getUuid(), moyenPaiement.getCode(), moyenPaiement.getLibelle());
    }
}
