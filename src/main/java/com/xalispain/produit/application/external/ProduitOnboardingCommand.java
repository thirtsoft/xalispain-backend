package com.xalispain.produit.application.external;


public record ProduitOnboardingCommand(
    String code,
    String nom,
    Integer prix,
    String unite,
    String categorieProduitCode
) {
}
