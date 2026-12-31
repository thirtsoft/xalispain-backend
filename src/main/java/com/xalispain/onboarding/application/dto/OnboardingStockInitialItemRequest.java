package com.xalispain.onboarding.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OnboardingStockInitialItemRequest(

    @NotBlank(message = "L'article de stock est obligatoire.")
    String code,

    @NotBlank(message = "L'unité est obligatoire.")
    @Size(max = 30, message = "L'unité ne peut pas dépasser 30 caractères.")
    String unite,

    @NotNull(message = "La quantité est obligatoire.")
    @DecimalMin(value = "0", message = "La quantité ne peut pas être négative.")
    BigDecimal quantite
) {
}
