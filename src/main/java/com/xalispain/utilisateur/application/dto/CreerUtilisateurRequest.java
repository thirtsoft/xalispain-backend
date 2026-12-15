package com.xalispain.utilisateur.application.dto;

import com.xalispain.utilisateur.domain.model.ProviderAuthentification;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerUtilisateurRequest(

    @NotBlank
    @Size(max = 120)
    String nom,

    @NotBlank
    @Size(max = 120)
    String prenom,

    @NotBlank
    @Email
    @Size(max = 150)
    String email,

    @Size(min = 8, max = 255)
    String motDePasse,

    ProviderAuthentification providerAuthentification

) {
}
