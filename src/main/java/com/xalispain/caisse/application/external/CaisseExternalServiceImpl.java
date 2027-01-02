package com.xalispain.caisse.application.external;

import com.xalispain.caisse.application.dto.MoyenPaiementConfigurationCommand;
import com.xalispain.caisse.application.service.CaisseService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CaisseExternalServiceImpl implements CaisseExternalService {

    private final CaisseService caisseService;

    public CaisseExternalServiceImpl(CaisseService caisseService) {
        this.caisseService = caisseService;
    }

    @Override
    @Transactional
    public void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
    ) {
        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            List<MoyenPaiementConfigurationCommand> commandes = moyensPaiement
                .stream()
                .map(moyenPaiement ->
                    new MoyenPaiementConfigurationCommand(moyenPaiement.code())
                )
                .toList();

            caisseService.configurer(boulangerieUuid, commandes);

        } finally {
            BoulangerieContext.clear();
        }
    }
}
