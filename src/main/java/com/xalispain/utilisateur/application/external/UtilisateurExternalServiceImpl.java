package com.xalispain.utilisateur.application.external;

import com.xalispain.onboarding.application.external.UtilisateurExternalService;
import com.xalispain.utilisateur.application.service.UtilisateurService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UtilisateurExternalServiceImpl implements UtilisateurExternalService {

    private final UtilisateurService utilisateurService;

    public UtilisateurExternalServiceImpl(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Override
    public void rattacherBoulangerie(UUID utilisateurUuid, UUID entrepriseUuid) {
        utilisateurService.rattacherBoulangerie(utilisateurUuid, entrepriseUuid);
    }

    @Override
    public void affecterRole(UUID utilisateurUuid, UUID roleUuid) {
        utilisateurService.affecterRole(utilisateurUuid, roleUuid);
    }
}
