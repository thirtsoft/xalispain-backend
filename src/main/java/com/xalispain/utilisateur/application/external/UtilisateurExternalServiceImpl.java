package com.xalispain.utilisateur.application.external;

import com.xalispain.utilisateur.application.external.dto.UtilisateurExternalInfo;
import com.xalispain.utilisateur.application.service.UtilisateurService;
import com.xalispain.utilisateur.application.dto.UtilisateurResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UtilisateurExternalServiceImpl implements UtilisateurExternalService {

    private final UtilisateurService utilisateurService;

    public UtilisateurExternalServiceImpl(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @Override
    @Transactional
    public UtilisateurExternalInfo rechercherParUuid(UUID utilisateurUuid) {
        UtilisateurResponse utilisateur =
            utilisateurService.rechercherParUuid(utilisateurUuid);

        return new UtilisateurExternalInfo(
            utilisateur.uuid(),
            utilisateur.nom(),
            utilisateur.prenom(),
            utilisateur.mobile(),
            utilisateur.email(),
            utilisateur.providerAuthentification(),
            utilisateur.recordStatus()
        );
    }
}
