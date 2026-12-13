package com.xalispain.boulangerie.application.service;

import com.xalispain.boulangerie.application.dto.ModifierParametresBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ParametresBoulangerieResponse;
import com.xalispain.boulangerie.domain.model.ParametresBoulangerie;
import com.xalispain.boulangerie.infrastructure.persistence.ParametresBoulangerieRepository;
import com.xalispain.shared.tenant.BoulangerieContext;
import com.xalispain.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ParametresBoulangerieService {

    private final ParametresBoulangerieRepository repository;

    public ParametresBoulangerieResponse afficher() {
        UUID boulangerieUuid = BoulangerieContext.getBoulangerieUuid();
        return repository.findByBoulangerieUuid(boulangerieUuid)
            .map(this::toResponse).orElseThrow(() ->
                new ResourceNotFoundException(
                    "Paramètres de la boulangerie introuvables"
                )
            );
    }

    public ParametresBoulangerieResponse modifier(ModifierParametresBoulangerieRequest request) {
        UUID boulangerieUuid = BoulangerieContext.getBoulangerieUuid();
        ParametresBoulangerie parametres = repository.findByBoulangerieUuid(boulangerieUuid).orElseThrow(() ->
            new ResourceNotFoundException(
                "Paramètres de la boulangerie introuvables"
            )
        );

        parametres.setHeureOuverture(request.heureOuverture());
        parametres.setHeureFermeture(request.heureFermeture());
        parametres.setHeureDebutSolde(request.heureDebutSolde());
        parametres.setHeureFinSolde(request.heureFinSolde());
        parametres.setObjectifYieldFarine(request.objectifYieldFarine());
        parametres.setSeuilAlerteEcartCaisse(request.seuilAlerteEcartCaisse());
        parametres.setNbCaissesPhysiques(request.nbCaissesPhysiques());
        parametres.setModuleLivreursActif(request.moduleLivreursActif());
        parametres.setModuleRestaurantsActif(request.moduleRestaurantsActif());
        parametres.setModuleEvenementielActif(request.moduleEvenementielActif());
        parametres.setModuleConsommablesActif(request.moduleConsommablesActif());
        return toResponse(repository.save(parametres));
    }

    private ParametresBoulangerieResponse toResponse(ParametresBoulangerie parametres) {
        return new ParametresBoulangerieResponse(
            parametres.getUuid(),
            parametres.getBoulangerieUuid(),
            parametres.getHeureOuverture(),
            parametres.getHeureFermeture(),
            parametres.getHeureDebutSolde(),
            parametres.getHeureFinSolde(),
            parametres.getObjectifYieldFarine(),
            parametres.getSeuilAlerteEcartCaisse(),
            parametres.getNbCaissesPhysiques(),
            parametres.isModuleLivreursActif(),
            parametres.isModuleRestaurantsActif(),
            parametres.isModuleEvenementielActif(),
            parametres.isModuleConsommablesActif()
        );
    }
}
