package com.xalispain.utilisateur.application.external;

import com.xalispain.utilisateur.application.external.dto.OnboardingRoleBoulangerieInfo;

import java.util.UUID;

public interface RoleBoulangerieExternalService {

    OnboardingRoleBoulangerieInfo creerRoleProprietaire(UUID boulangerieUuid);

    OnboardingRoleBoulangerieInfo rechercherRoleProprietaire(UUID boulangerieUuid);

}
