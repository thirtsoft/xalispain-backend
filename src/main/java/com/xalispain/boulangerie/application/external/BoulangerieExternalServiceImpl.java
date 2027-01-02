package com.xalispain.boulangerie.application.external;

import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.external.dto.BoulangerieOnboardingInfo;
import com.xalispain.boulangerie.application.service.BoulangerieService;
import com.xalispain.boulangerie.application.service.ParametresBoulangerieService;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
public class BoulangerieExternalServiceImpl implements BoulangerieExternalService {

    private final BoulangerieService boulangerieService;
    private final ParametresBoulangerieService parametresBoulangerieService;

    public BoulangerieExternalServiceImpl(
        BoulangerieService boulangerieService,
        ParametresBoulangerieService parametresBoulangerieService
    ) {
        this.boulangerieService = boulangerieService;
        this.parametresBoulangerieService = parametresBoulangerieService;
    }

    @Override
    @Transactional
    public BoulangerieOnboardingInfo creerPourOnboarding(
        UUID utilisateurUuid,
        String nom, String telephone,
        String adresse, String modeVente
    ) {
        BoulangerieResponse boulangerie = boulangerieService.creerBoulangerieDepuisOnboarding(
            nom, telephone, adresse
        );

        UUID boulangerieUuid = boulangerie.uuid();

        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            parametresBoulangerieService.creerDepuisOnboarding(boulangerieUuid, modeVente);

        } finally {
            BoulangerieContext.clear();
        }

        return new BoulangerieOnboardingInfo(
            boulangerieUuid,
            boulangerie.nom(),
            boulangerie.telephone(),
            boulangerie.adresse()
        );
    }

    @Override
    @Transactional
    public void modifierPourOnboarding(
        UUID boulangerieUuid,
        String nom, String telephone,
        String adresse, String modeVente
    ) {
        boulangerieService.modifierDepuisOnboarding(
            boulangerieUuid, nom, telephone, adresse
        );

        try {
            BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

            parametresBoulangerieService.modifierDepuisOnboarding(boulangerieUuid, modeVente);

        } finally {
            BoulangerieContext.clear();
        }
    }
}
