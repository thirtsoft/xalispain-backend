package com.xalispain.boulangerie.application.external;

import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.service.BoulangerieService;
import com.xalispain.onboarding.application.external.BoulangerieExternalService;
import org.springframework.stereotype.Service;

@Service
public class BoulangerieExternalServiceImpl implements BoulangerieExternalService {

    private final BoulangerieService boulangerieService;

    public BoulangerieExternalServiceImpl(BoulangerieService boulangerieService) {
        this.boulangerieService = boulangerieService;
    }

    @Override
    public BoulangerieOnboardingInfo creer(String nom, String telephone, String email, String adresse, String type) {
        BoulangerieResponse response = boulangerieService.creerBoulangerieDepuisOnboarding(
            nom, telephone, email, adresse, type);


        return new BoulangerieOnboardingInfo(response.uuid(), response.nom(), response.telephone(), response.email());
    }
}
