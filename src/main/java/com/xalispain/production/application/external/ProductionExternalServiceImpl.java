package com.xalispain.production.application.external;

import com.xalispain.production.application.dto.LotProductionEnregistrementCommand;
import com.xalispain.production.application.service.LotProductionService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductionExternalServiceImpl implements ProductionExternalService {

    private final LotProductionService lotProductionService;

    public ProductionExternalServiceImpl(LotProductionService lotProductionService) {
        this.lotProductionService = lotProductionService;
    }

    @Override
    @Transactional
    public void enregistrerDepuisOnboarding(
        UUID boulangerieUuid, UUID employeUuid,
        List<ProductionOnboardingCommand> productions
    ) {
        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            List<LotProductionEnregistrementCommand> commandes = productions
                .stream()
                .map(production ->
                    new LotProductionEnregistrementCommand(
                        production.produitUuid(),
                        production.quantiteProduite()
                    )
                )
                .toList();

            lotProductionService.enregistrer(boulangerieUuid, employeUuid, commandes);

        } finally {
            BoulangerieContext.clear();
        }
    }
}
