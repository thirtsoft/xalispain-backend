package com.xalispain.production.application.service;

import com.xalispain.production.application.dto.LotProductionEnregistrementCommand;
import com.xalispain.production.domain.model.LotProduction;
import com.xalispain.production.domain.model.TypeFournee;
import com.xalispain.production.infrastructure.persistence.LotProductionRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class LotProductionService {

    private final LotProductionRepository repository;
    private final Clock clock;

    public LotProductionService(
        LotProductionRepository repository,
        Clock clock
    ) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public void enregistrer(
        UUID boulangerieUuid, UUID employeUuid,
        List<LotProductionEnregistrementCommand> productions
    ) {
        verifierParametres(boulangerieUuid, employeUuid, productions);

        LocalDate dateProduction = LocalDate.now(clock);
        LocalTime heureProduction = LocalTime.now(clock);
        TypeFournee typeFournee = determinerTypeFournee(heureProduction);

        for (LotProductionEnregistrementCommand production : productions) {
            creerLotProduction(
                boulangerieUuid,
                employeUuid,
                production,
                dateProduction,
                heureProduction,
                typeFournee
            );
        }
    }

    private void creerLotProduction(
        UUID boulangerieUuid,
        UUID employeUuid,
        LotProductionEnregistrementCommand command,
        LocalDate dateProduction,
        LocalTime heureProduction,
        TypeFournee typeFournee
    ) {
        LotProduction lot = new LotProduction();

        lot.setBoulangerieUuid(boulangerieUuid);
        lot.setProduitUuid(command.produitUuid());

        lot.setRecetteUuid(null);

        lot.setDateProduction(dateProduction);
        lot.setHeureProduction(heureProduction);

        lot.setFourneeNumero(1);
        lot.setTypeFournee(typeFournee);

        lot.setQuantiteProduite(command.quantiteProduite());
        lot.setQuantiteRebut(0);

        lot.setEmployeUuid(employeUuid);

        lot.setCoutFarine(null);

        repository.save(lot);
    }

    private TypeFournee determinerTypeFournee(LocalTime heure) {

        if (heure.isBefore(LocalTime.of(10, 0))) {
            return TypeFournee.NUIT;
        }

        if (heure.isBefore(LocalTime.of(18, 0))) {
            return TypeFournee.APRES_MIDI;
        }

        return TypeFournee.SOIR;
    }

    private void verifierParametres(
        UUID boulangerieUuid, UUID employeUuid,
        List<LotProductionEnregistrementCommand> productions
    ) {
        if (boulangerieUuid == null) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "La boulangerie est obligatoire pour enregistrer la production."
            );
        }

        if (employeUuid == null) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "L'employé responsable de la production est obligatoire."
            );
        }

        if (productions == null || productions.isEmpty()) {
            throw new BusinessException(
                ErrorCode.CONFLICT,
                "Au moins une production doit être renseignée."
            );
        }

        for (LotProductionEnregistrementCommand production : productions) {

            if (production.produitUuid() == null) {
                throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Le produit est obligatoire pour enregistrer une production."
                );
            }

            if (production.quantiteProduite() == null
                || production.quantiteProduite() <= 0) {

                throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "La quantité produite doit être supérieure à zéro."
                );
            }
        }
    }
}
