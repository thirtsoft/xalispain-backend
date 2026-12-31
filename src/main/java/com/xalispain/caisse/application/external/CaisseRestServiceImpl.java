package com.xalispain.caisse.application.external;

import com.xalispain.caisse.application.service.CaisseService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CaisseRestServiceImpl implements CaisseRestService {

    private final CaisseService caisseService;

    public CaisseRestServiceImpl(CaisseService caisseService) {
        this.caisseService = caisseService;
    }

    @Override
    public void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
    ) {
        caisseService.configurerDepuisOnboarding(boulangerieUuid, moyensPaiement);
    }

}
