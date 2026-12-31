package com.xalispain.onboarding.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OnboardingConsommableStockInitialRequest(
    UUID consommableReferentielUuid,
    BigDecimal quantite
) {}
