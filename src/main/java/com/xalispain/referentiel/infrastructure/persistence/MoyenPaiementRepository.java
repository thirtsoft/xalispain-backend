package com.xalispain.referentiel.infrastructure.persistence;

import com.xalispain.referentiel.domain.model.MoyenPaiement;
import com.xalispain.shared.persistence.RecordStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MoyenPaiementRepository extends JpaRepository<MoyenPaiement, Long> {

    Optional<MoyenPaiement> findByUuid(UUID uuid);

    Optional<MoyenPaiement> findByCode(String code);

    Optional<MoyenPaiement> findByCodeAndRecordStatus(
        String code, RecordStatus recordStatus
    );

    List<MoyenPaiement> findAllByRecordStatusOrderByIdAsc(
        RecordStatus recordStatus
    );

    boolean existsByCode(String code);
}
