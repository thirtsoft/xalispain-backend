package com.xalispain.onboarding.application.external;

import java.util.UUID;

public interface UtilisateurExternalService {

    void rattacherBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid);

    void affecterRole(UUID utilisateurUuid, UUID roleUuid);
}