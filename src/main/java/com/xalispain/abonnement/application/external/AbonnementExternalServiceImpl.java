package com.xalispain.abonnement.application.external;

import com.xalispain.abonnement.application.dto.AbonnementResponse;
import com.xalispain.abonnement.application.dto.CreerAbonnementRequest;
import com.xalispain.abonnement.application.service.AbonnementService;
import com.xalispain.onboarding.application.external.AbonnementExternalService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AbonnementExternalServiceImpl implements AbonnementExternalService {

    private final AbonnementService abonnementService;

    public AbonnementExternalServiceImpl(AbonnementService abonnementService) {
        this.abonnementService = abonnementService;
    }

    @Override
    public AbonnementOnboardingInfo creerEssai(UUID boulangerieUuid, UUID planUuid, LocalDate dateDebut) {

        AbonnementResponse abonnement = abonnementService.creer(
            new CreerAbonnementRequest(planUuid, dateDebut)
        );

        return new AbonnementOnboardingInfo(
            abonnement.uuid(),
            abonnement.boulangerieUuid(),
            abonnement.planUuid(),
            abonnement.dateDebut(),
            abonnement.dateFin(),
            abonnement.statut().name()
        );
    }
}
