package com.xalispain.produit.application.external.dto;


public record ProduitOnboardingCommand(
    String code,
    String nom,
    Integer prix,
    String categorieProduitCode
) {
}
