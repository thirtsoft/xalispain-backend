package com.xalispain.production.application.external;

import java.util.List;
import java.util.UUID;

public interface ProductionExternalService {

    void enregistrerDepuisOnboarding(
        UUID boulangerieUuid, UUID employeUuid,
        List<ProductionOnboardingCommand> productions
    );
}
