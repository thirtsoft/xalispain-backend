package com.xalispain.utilisateur.application.external;

import java.util.UUID;

public interface MemberBoulangerExternalService {

    void creerMembreBoulangerie(UUID utilisateurUuid, UUID boulangerieUuid, UUID roleUuid);
}
