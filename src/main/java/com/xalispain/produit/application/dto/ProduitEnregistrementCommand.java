package com.xalispain.produit.application.dto;


public record ProduitEnregistrementCommand(
    String code,
    String nom,
    Integer prix,
    String categorieProduitCode
) {
}
