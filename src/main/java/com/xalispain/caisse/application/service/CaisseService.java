package com.xalispain.caisse.application.service;

import com.xalispain.caisse.application.dto.MoyenPaiementConfigurationCommand;
import com.xalispain.caisse.domain.model.CaissePhysique;
import com.xalispain.caisse.domain.model.MoyenPaiementBoulangerie;
import com.xalispain.caisse.infrastructure.persistence.CaissePhysiqueRepository;
import com.xalispain.caisse.infrastructure.persistence.MoyenPaiementBoulangerieRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.xalispain.shared.utilis.Constants.CODE_CAISSE_PRINCIPALE;
import static com.xalispain.shared.utilis.Constants.NOM_CAISSE_PRINCIPALE;

@Service
public class CaisseService {

    private final CaissePhysiqueRepository caissePhysiqueRepository;
    private final MoyenPaiementBoulangerieRepository moyenPaiementBoulangerieRepository;
    private final ReferentielRestService referentielRestService;

    public CaisseService(
        CaissePhysiqueRepository caissePhysiqueRepository,
        MoyenPaiementBoulangerieRepository moyenPaiementBoulangerieRepository,
        ReferentielRestService referentielRestService
    ) {
        this.caissePhysiqueRepository = caissePhysiqueRepository;
        this.moyenPaiementBoulangerieRepository = moyenPaiementBoulangerieRepository;
        this.referentielRestService = referentielRestService;
    }

    @Transactional
    public void configurer(
        UUID boulangerieUuid,
        List<MoyenPaiementConfigurationCommand> moyensPaiement
    ) {
        verifierParametres(boulangerieUuid, moyensPaiement);

        synchroniserMoyensPaiement(boulangerieUuid, moyensPaiement);

        creerOuVerifierCaissePrincipale(boulangerieUuid);
    }

    private void verifierParametres(
        UUID boulangerieUuid,
        List<MoyenPaiementConfigurationCommand> moyensPaiement
    ) {
        if (boulangerieUuid == null) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "La boulangerie est obligatoire."
            );
        }

        if (moyensPaiement == null || moyensPaiement.isEmpty()) {
            throw new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                "Au moins un moyen de paiement doit être sélectionné."
            );
        }
    }

    private void synchroniserMoyensPaiement(
        UUID boulangerieUuid,
        List<MoyenPaiementConfigurationCommand> moyensPaiement
    ) {
        List<UUID> moyensSelectionnes = moyensPaiement.stream()
            .map(MoyenPaiementConfigurationCommand::code)
            .map(String::trim)
            .filter(code -> !code.isBlank())
            .distinct()
            .map(referentielRestService::recupererMoyenPaiementUuidParCode)
            .toList();

        List<MoyenPaiementBoulangerie> configurations = moyenPaiementBoulangerieRepository
            .findAllByBoulangerieUuid(boulangerieUuid);

        for (MoyenPaiementBoulangerie configuration : configurations) {
            configuration.setActif(moyensSelectionnes.contains(configuration.getMoyenPaiementUuid())
            );
        }

        moyenPaiementBoulangerieRepository.saveAll(configurations);

        for (UUID moyenPaiementUuid : moyensSelectionnes) {
            boolean existe = configurations.stream()
                .anyMatch(configuration ->
                    configuration.getMoyenPaiementUuid().equals(moyenPaiementUuid));

            if (!existe) {
                MoyenPaiementBoulangerie configuration = MoyenPaiementBoulangerie.builder()
                    .moyenPaiementUuid(moyenPaiementUuid)
                    .actif(true)
                    .build();

                moyenPaiementBoulangerieRepository.save(configuration);
            }
        }
    }

    private void creerOuVerifierCaissePrincipale(UUID boulangerieUuid) {
        caissePhysiqueRepository
            .findByBoulangerieUuidAndPrincipaleTrue(boulangerieUuid)
            .orElseGet(() ->
                caissePhysiqueRepository.save(
                    CaissePhysique.builder()
                        .code(CODE_CAISSE_PRINCIPALE)
                        .nom(NOM_CAISSE_PRINCIPALE)
                        .active(true)
                        .principale(true)
                        .build()
                )
            );
    }
}
