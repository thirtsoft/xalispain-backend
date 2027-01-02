package com.xalispain.boulangerie.application.external.dto;

import java.util.UUID;

public record BoulangerieOnboardingInfo(
    UUID uuid,
    String nom,
    String telephone,
    String address
) {
}
