package com.xalispain.utilisateur.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModifierUtilisateurRequest(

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

    @Size(max = 30)
    String mobile

) {
}
