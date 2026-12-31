package com.xalispain.production.infrastructure.persistence;

import com.xalispain.production.domain.model.LotProduction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LotProductionRepository
    extends JpaRepository<LotProduction, Long> {

    List<LotProduction>
    findAllByBoulangerieUuidAndDateProductionOrderByDateProductionDescHeureProductionDesc(
        UUID boulangerieUuid, LocalDate dateProduction
    );

    List<LotProduction> findAllByBoulangerieUuidAndProduitUuidAndDateProduction(
        UUID boulangerieUuid, UUID produitUuid, LocalDate dateProduction
    );
}
