package com.xalispain.referentiel.application.external;

import com.xalispain.referentiel.infrastructure.persistence.CategoryProduitRepository;
import com.xalispain.referentiel.infrastructure.persistence.DeviseRepository;
import com.xalispain.referentiel.infrastructure.persistence.IngredientReferentielRepository;
import com.xalispain.referentiel.infrastructure.persistence.MoyenPaiementRepository;
import com.xalispain.referentiel.infrastructure.persistence.PaysRepository;
import com.xalispain.referentiel.infrastructure.persistence.RegionRepository;
import com.xalispain.shared.exception.BusinessException;
import com.xalispain.shared.exception.ErrorCode;
import com.xalispain.shared.persistence.RecordStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static com.xalispain.shared.utilis.Constants.DEFAULT_COUNTRY;
import static com.xalispain.shared.utilis.Constants.DEFAULT_DEVICE;

@Service
@RequiredArgsConstructor
public class ReferentielRestService {

    private final PaysRepository paysRepository;
    private final RegionRepository regionRepository;
    private final DeviseRepository deviseRepository;
    private final CategoryProduitRepository categoryProduitRepository;
    private final MoyenPaiementRepository moyenPaiementRepository;
    private final IngredientReferentielRepository  ingredientReferentielRepository;

    public UUID recupererSenegalUUID() {
        return paysRepository.findByCode(DEFAULT_COUNTRY).orElseThrow(() ->
            new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Pays Sénégal introuvable : " + DEFAULT_COUNTRY
            )
        ).getUuid();
    }

    public void verifierPaysExiste(UUID paysUuid) {
        if (!paysRepository.existsByUuid(paysUuid)) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Pays introuvable : " + paysUuid
            );
        }
    }

    public void verifierRegionExiste(UUID regionUuid) {
        if (!regionRepository.existsByUuid(regionUuid)) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Région introuvable : " + regionUuid
            );
        }
    }

    public String recupererRegionLibelle(UUID regionUuid) {
        return regionRepository.findByUuid(regionUuid).orElseThrow(() ->
            new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Region introuvable : " + regionUuid
            )
        ).getNom();
    }

    public void verifierDeviseExiste(UUID deviseUuid) {
        if (!deviseRepository.existsByUuid(deviseUuid)) {
            throw new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Devise introuvable : " + deviseUuid
            );
        }
    }

    public String recupererDeviseLibelle(UUID deviseUuid) {
        return deviseRepository.findByUuid(deviseUuid).orElseThrow(() ->
            new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Libellé devise introuvable : " + deviseUuid
            )
        ).getNom();
    }

    public UUID recupererDeviseXOF() {
        return deviseRepository.findByCode(DEFAULT_DEVICE).orElseThrow(() ->
            new BusinessException(
                ErrorCode.RESOURCE_NOT_FOUND,
                "Devise XOF introuvable : " + DEFAULT_DEVICE
            )
        ).getUuid();
    }

    public UUID recupererCategorieProduitUUID(String code) {
        return categoryProduitRepository.findByCodeAndRecordStatus(code, RecordStatus.ACTIVE)
            .orElseThrow(() ->
                new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Catégorie produit introuvable avec ce code : " + code
                )
            ).getUuid();
    }

    public UUID recupererMoyenPaiementUuidParCode(String code) {
        return moyenPaiementRepository.findByCodeAndRecordStatus(code, RecordStatus.ACTIVE)
            .orElseThrow(() ->
                new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Moyen paiement produit introuvable avec ce code : " + code
                )
            ).getUuid();
    }


    

    public void verifierIngredientExiste(UUID uuid) {
        ingredientReferentielRepository.findByUuid(uuid)
            .orElseThrow(() ->
                new BusinessException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Ingrédient référentiel introuvable avec ce code : " + uuid
                )
            );
    }
}
