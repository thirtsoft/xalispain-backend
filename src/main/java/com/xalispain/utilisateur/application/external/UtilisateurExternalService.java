package com.xalispain.utilisateur.application.external;

import com.xalispain.utilisateur.application.external.dto.UtilisateurExternalInfo;

import java.util.UUID;

public interface UtilisateurExternalService {

    UtilisateurExternalInfo rechercherParUuid(UUID utilisateurUuid);
}
