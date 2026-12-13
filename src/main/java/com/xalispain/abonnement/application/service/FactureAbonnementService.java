package com.xalispain.abonnement.application.service;

import com.xalispain.abonnement.application.dto.CreerFactureAbonnementRequest;
import com.xalispain.abonnement.application.dto.FactureAbonnementResponse;
import com.xalispain.abonnement.application.dto.ModifierStatutFactureAbonnementRequest;
import com.xalispain.abonnement.domain.exception.FactureAbonnementNumeroAlreadyExistsException;
import com.xalispain.abonnement.domain.model.Abonnement;
import com.xalispain.abonnement.domain.model.FactureAbonnement;
import com.xalispain.abonnement.domain.model.StatutFactureAbonnement;
import com.xalispain.abonnement.infrastructure.persistence.AbonnementRepository;
import com.xalispain.abonnement.infrastructure.persistence.FactureAbonnementRepository;
import com.xalispain.shared.persistence.RecordStatus;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class FactureAbonnementService {

    private static final DateTimeFormatter YEAR = DateTimeFormatter.ofPattern("yyyy");

    private final FactureAbonnementRepository factureRepository;
    private final AbonnementRepository abonnementRepository;
    private final Clock clock;

    public FactureAbonnementService(FactureAbonnementRepository factureRepository, AbonnementRepository abonnementRepository, Clock clock) {
        this.factureRepository = factureRepository;
        this.abonnementRepository = abonnementRepository;
        this.clock = clock;
    }

    @Transactional
    public FactureAbonnementResponse creer(CreerFactureAbonnementRequest request) {
        Abonnement abonnement = abonnementRepository.findByUuid(request.abonnementUuid())
            .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, " " + request.abonnementUuid()));
        if (!abonnement.getBoulangerieUuid().equals(request.boulangerieUuid())) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "L'entreprise de la facture ne correspond pas "
                    + "à l'entreprise de l'abonnement."
            );
        }

        String numero = request.numero();

        if (numero == null || numero.isBlank()) {
            numero = genererNumero();
        } else {
            numero = numero.trim().toUpperCase(Locale.ROOT);
        }

        if (factureRepository.existsByNumero(numero)) {
            throw new FactureAbonnementNumeroAlreadyExistsException(numero);
        }

        FactureAbonnement facture = getFactureAbonnement(request, abonnement, numero);

        FactureAbonnement saved = factureRepository.save(facture);
        return toResponse(saved);
    }

    private static FactureAbonnement getFactureAbonnement(CreerFactureAbonnementRequest request, Abonnement abonnement, String numero) {
        FactureAbonnement facture = new FactureAbonnement();
        facture.setBoulangerieUuid(request.boulangerieUuid());
        facture.setAbonnement(abonnement);
        facture.setNumero(numero);
        facture.setDateEmission(request.dateEmission());
        facture.setDateEcheance(request.dateEcheance());
        facture.setMontant(request.montant());
        facture.setStatutFactureAbonnement(StatutFactureAbonnement.EN_ATTENTE);
        facture.setRecordStatus(RecordStatus.ACTIVE);
        return facture;
    }

    public FactureAbonnementResponse rechercher(UUID uuid) {
        return toResponse(factureRepository.findByUuid(uuid)
            .orElseThrow(() ->
                new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Facture n'existe pas"))
        );
    }

    public List<FactureAbonnementResponse> listerParEntreprise(UUID entrepriseUuid) {
        return factureRepository.findAllByBoulangerieUuidOrderByDateEmissionDesc(entrepriseUuid)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public FactureAbonnementResponse modifierStatut(UUID uuid, ModifierStatutFactureAbonnementRequest request) {
        FactureAbonnement facture = factureRepository.findByUuid(uuid).orElseThrow(() ->
            new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Facture n'existe pas"));
        facture.setStatutFactureAbonnement(request.statutFactureAbonnement());
        return toResponse(factureRepository.save(facture));
    }

    private String genererNumero() {
        String prefix = "FAC-" + LocalDate.now(clock).format(YEAR) + "-";
        long n = factureRepository.count() + 1L;
        String numero = prefix + String.format("%06d", n);
        while (factureRepository.existsByNumero(numero)) {
            n++;
            numero = prefix + String.format("%06d", n);
        }
        return numero;
    }

    private FactureAbonnementResponse toResponse(FactureAbonnement facture) {
        return new FactureAbonnementResponse(
            facture.getUuid(),
            facture.getBoulangerieUuid(),
            facture.getAbonnement().getUuid(),
            facture.getNumero(),
            facture.getDateEmission(),
            facture.getDateEcheance(),
            facture.getMontant(),
            facture.getStatutFactureAbonnement(),
            facture.getRecordStatus()
        );
    }
}
