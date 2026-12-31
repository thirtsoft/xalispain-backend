package com.xalispain.caisse.application.service;

import com.xalispain.caisse.application.external.OnboardingMoyenPaiementCommand;
import com.xalispain.caisse.domain.model.CaissePhysique;
import com.xalispain.caisse.domain.model.MoyenPaiementBoulangerie;
import com.xalispain.caisse.infrastructure.persistence.CaissePhysiqueRepository;
import com.xalispain.caisse.infrastructure.persistence.MoyenPaiementBoulangerieRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.tenant.BoulangerieContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CaisseService {

    private static final String CODE_CAISSE_PRINCIPALE = "CAISSE-1";
    private static final String NOM_CAISSE_PRINCIPALE = "Caisse principale";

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
    public void configurerDepuisOnboarding(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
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

        BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

        try {
            synchroniserMoyensPaiement(boulangerieUuid, moyensPaiement);

            creerOuVerifierCaissePrincipale(boulangerieUuid);

        } finally {
            BoulangerieContext.clear();
        }
    }

    private void synchroniserMoyensPaiement(
        UUID boulangerieUuid,
        List<OnboardingMoyenPaiementCommand> moyensPaiement
    ) {
        List<UUID> moyensSelectionnes = moyensPaiement.stream()
            .map(OnboardingMoyenPaiementCommand::code)
            .map(String::trim)
            .filter(code -> !code.isBlank())
            .distinct()
            .map(referentielRestService::recupererMoyenPaiementUuidParCode)
            .toList();

        List<MoyenPaiementBoulangerie> configurations = moyenPaiementBoulangerieRepository
            .findAllByBoulangerieUuid(boulangerieUuid);

        for (MoyenPaiementBoulangerie configuration : configurations) {
            configuration.setActif(moyensSelectionnes.contains(configuration.getMoyenPaiementUuid()));
        }

        moyenPaiementBoulangerieRepository.saveAll(configurations);

        for (UUID moyenPaiementUuid : moyensSelectionnes) {
            boolean existe = configurations
                .stream()
                .anyMatch(configuration ->
                    configuration.getMoyenPaiementUuid().equals(moyenPaiementUuid)
                );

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
        caissePhysiqueRepository.findByBoulangerieUuidAndPrincipaleTrue(boulangerieUuid)
            .orElseGet(() ->
                caissePhysiqueRepository.save(CaissePhysique.builder()
                    .code(CODE_CAISSE_PRINCIPALE)
                    .nom(NOM_CAISSE_PRINCIPALE)
                    .active(true)
                    .principale(true)
                    .build()
                )
            );
    }
}
