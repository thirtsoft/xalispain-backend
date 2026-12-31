package com.xalispain.production.application.external;

import com.xalispain.production.application.service.LotProductionService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductionRestServiceImpl implements ProductionRestService {

    private final LotProductionService lotProductionService;

    public ProductionRestServiceImpl(
        LotProductionService lotProductionService
    ) {
        this.lotProductionService = lotProductionService;
    }

    @Override
    @Transactional
    public void enregistrerDepuisOnboarding(
        UUID boulangerieUuid,
        UUID employeUuid,
        List<ProductionOnboardingCommand> productions
    ) {
        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            lotProductionService.enregistrerDepuisOnboarding(
                boulangerieUuid, employeUuid, productions
            );

        } finally {
            BoulangerieContext.clear();
        }
    }
}
