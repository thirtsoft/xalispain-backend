package com.xalispain.boulangerie.application.service;

import com.xalispain.boulangerie.application.dto.BoulangerieListResponse;
import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.dto.CreerBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ModifierBoulangerieRequest;
import com.xalispain.boulangerie.domain.model.Boulangerie;
import com.xalispain.boulangerie.infrastructure.persistence.BoulangerieRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.ResourceNotFoundException;
import com.xalispain.shared.utilis.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BoulangerieService {

    private final BoulangerieRepository repository;
    private final ReferentielRestService referentielService;

    public BoulangerieResponse ajouter(CreerBoulangerieRequest request) {

        verifierReferentiels(request.paysUuid(), request.regionUuid(), request.deviseUuid());

        Boulangerie boulangerie = Boulangerie.builder()
            .nom(request.nom())
            .raisonSociale(request.raisonSociale())
            .numeroIdentificationFiscal(request.numeroIdentificationFiscal())
            .registreCommerce(request.registreCommerce())
            .telephone(request.telephone())
            .email(request.email())
            .adresse(request.adresse())
            .ville(request.ville())
            .paysUuid(request.paysUuid())
            .regionUuid(request.regionUuid())
            .deviseUuid(request.deviseUuid())
            .tauxTva(request.tauxTva())
            .build();

        return toResponse(repository.save(boulangerie));
    }

    private Boulangerie findBoulangerieByUuid(UUID uuid) {
        return repository.findByUuid(uuid).orElseThrow(() ->
            new ResourceNotFoundException(
                "Boulangerie introuvable : " + uuid
            )
        );

    }

    public BoulangerieResponse creerBoulangerieDepuisOnboarding(String nom, String telephone, String adresse) {
        UUID countryCode = referentielService.recupererSenegalUUID();
        UUID countryDevice = referentielService.recupererDeviseXOF();
        Boulangerie boulangerie = new Boulangerie();
        boulangerie.setNom(nom);
        boulangerie.setTelephone(telephone);
        boulangerie.setAdresse(adresse);
        boulangerie.setPaysUuid(countryCode);
        boulangerie.setDeviseUuid(countryDevice);

        Boulangerie saved = repository.saveAndFlush(boulangerie);

        return toResponse(saved);
    }

    public void modifierDepuisOnboarding(UUID boulangerieUuid, String nom, String telephone, String adresse) {
        UUID countryCode = referentielService.recupererSenegalUUID();
        UUID countryDevice = referentielService.recupererDeviseXOF();
        Boulangerie boulangerie = findBoulangerieByUuid(boulangerieUuid);
        boulangerie.setNom(nom);
        boulangerie.setTelephone(telephone);
        boulangerie.setAdresse(adresse);
        boulangerie.setPaysUuid(countryCode);
        boulangerie.setDeviseUuid(countryDevice);

        repository.saveAndFlush(boulangerie);
    }


    public BoulangerieResponse modifier(UUID uuid, ModifierBoulangerieRequest request) {

        verifierReferentiels(request.paysUuid(), request.regionUuid(), request.deviseUuid());

        Boulangerie boulangerie = findBoulangerieByUuid(uuid);

        boulangerie.setNom(request.nom());
        boulangerie.setRaisonSociale(request.raisonSociale());
        boulangerie.setNumeroIdentificationFiscal(request.numeroIdentificationFiscal());
        boulangerie.setRegistreCommerce(request.registreCommerce());
        boulangerie.setTelephone(request.telephone());
        boulangerie.setEmail(request.email());
        boulangerie.setAdresse(request.adresse());
        boulangerie.setVille(request.ville());
        boulangerie.setPaysUuid(request.paysUuid());
        boulangerie.setRegionUuid(request.regionUuid());
        boulangerie.setDeviseUuid(request.deviseUuid());
        boulangerie.setTauxTva(request.tauxTva());

        return toResponse(repository.save(boulangerie));
    }

    public BoulangerieResponse rechercher(UUID uuid) {
        Boulangerie boulangerie = findBoulangerieByUuid(uuid);
        return toResponse(boulangerie);
    }

    public Page<BoulangerieListResponse> rechercher(String nom, String raisonSociale, UUID regionUuid, Pageable pageable) {
        String name = StringUtils.normaliserChamps(nom);
        String socialIdentity = StringUtils.normaliserChamps(raisonSociale);
        return repository.rechercher(name, socialIdentity, regionUuid, pageable)
            .map(this::toListResponse);
    }

    private void verifierReferentiels(UUID paysUuid, UUID regionUuid, UUID deviseUuid) {
        referentielService.verifierPaysExiste(paysUuid);
        if (regionUuid != null) {
            referentielService.verifierRegionExiste(regionUuid);
        }
        referentielService.verifierDeviseExiste(deviseUuid);
    }

    private BoulangerieResponse toResponse(Boulangerie boulangerie) {
        return new BoulangerieResponse(
            boulangerie.getUuid(),
            boulangerie.getNom(),
            boulangerie.getRaisonSociale(),
            boulangerie.getNumeroIdentificationFiscal(),
            boulangerie.getRegistreCommerce(),
            boulangerie.getTelephone(),
            boulangerie.getEmail(),
            boulangerie.getAdresse(),
            boulangerie.getVille(),
            boulangerie.getPaysUuid(),
            boulangerie.getRegionUuid(),
            boulangerie.getDeviseUuid(),
            boulangerie.getTauxTva()
        );
    }

    private BoulangerieListResponse toListResponse(Boulangerie boulangerie) {
        String regionLibelle = referentielService.recupererRegionLibelle(boulangerie.getRegionUuid());
        String deviseLibelle = referentielService.recupererDeviseLibelle(boulangerie.getDeviseUuid());
        return new BoulangerieListResponse(
            boulangerie.getUuid(),
            boulangerie.getNom(),
            boulangerie.getRaisonSociale(),
            boulangerie.getTelephone(),
            boulangerie.getEmail(),
            boulangerie.getAdresse(),
            regionLibelle,
            deviseLibelle,
            boulangerie.getTauxTva()
        );

    }

}
