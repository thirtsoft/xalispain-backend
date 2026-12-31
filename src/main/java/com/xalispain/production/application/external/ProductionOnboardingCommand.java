package com.xalispain.production.application.external;

import java.util.UUID;

public record ProductionOnboardingCommand(
    UUID produitUuid,
    Integer quantiteProduite
) {
}
