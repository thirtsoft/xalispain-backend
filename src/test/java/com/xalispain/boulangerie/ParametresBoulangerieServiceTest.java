package com.xalispain.boulangerie;

import com.xalispain.boulangerie.application.dto.ModifierParametresBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ParametresBoulangerieResponse;
import com.xalispain.boulangerie.application.service.ParametresBoulangerieService;
import com.xalispain.boulangerie.domain.model.ParametresBoulangerie;
import com.xalispain.boulangerie.infrastructure.persistence.ParametresBoulangerieRepository;
import com.xalispain.shared.tenant.BoulangerieContext;
import com.xalispain.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParametresBoulangerieServiceTest {

    @Mock
    private ParametresBoulangerieRepository repository;

    @InjectMocks
    private ParametresBoulangerieService service;

    private final UUID boulangerieUuid = UUID.randomUUID();

    @AfterEach
    void nettoyerContexte() {
        BoulangerieContext.clear();
    }

    @Test
    void doitAfficherLesParametresDeLaBoulangerie() {
        BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

        ParametresBoulangerie parametres = creerParametres();

        when(repository.findByBoulangerieUuid(boulangerieUuid)).thenReturn(Optional.of(parametres));

        ParametresBoulangerieResponse response = service.afficher();

        assertThat(response).isNotNull();
        assertThat(response.uuid()).isEqualTo(parametres.getUuid());
        assertThat(response.boulangerieUuid()).isEqualTo(boulangerieUuid);
        assertThat(response.heureOuverture()).isEqualTo(LocalTime.of(6, 0));
        assertThat(response.heureFermeture()).isEqualTo(LocalTime.of(22, 0));
        assertThat(response.nbCaissesPhysiques()).isEqualTo(2);
        assertThat(response.moduleLivreursActif()).isTrue();
    }

    @Test
    void doitLeverUneExceptionSiLesParametresSontIntrouvables() {
        BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

        when(repository.findByBoulangerieUuid(boulangerieUuid)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.afficher())
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Paramètres de la boulangerie introuvables");
    }

    @Test
    void doitModifierLesParametres() {
        BoulangerieContext.setBoulangerieUuid(boulangerieUuid);
        ParametresBoulangerie parametres = creerParametres();
        ModifierParametresBoulangerieRequest request = new ModifierParametresBoulangerieRequest(
            LocalTime.of(7, 0),
            LocalTime.of(23, 0),
            LocalTime.of(18, 0),
            LocalTime.of(21, 0),
            new BigDecimal("72.500"),
            new BigDecimal("5000.00"),
            3,
            false,
            true,
            true,
            false
        );

        when(repository.findByBoulangerieUuid(boulangerieUuid)).thenReturn(Optional.of(parametres));

        when(repository.save(any(ParametresBoulangerie.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ParametresBoulangerieResponse response = service.modifier(request);
        assertThat(response.heureOuverture()).isEqualTo(LocalTime.of(7, 0));
        assertThat(response.heureFermeture()).isEqualTo(LocalTime.of(23, 0));
        assertThat(response.heureDebutSolde()).isEqualTo(LocalTime.of(18, 0));
        assertThat(response.heureFinSolde()).isEqualTo(LocalTime.of(21, 0));
        assertThat(response.objectifYieldFarine()).isEqualByComparingTo("72.500");
        assertThat(response.seuilAlerteEcartCaisse()).isEqualByComparingTo("5000.00");
        assertThat(response.nbCaissesPhysiques()).isEqualTo(3);
        assertThat(response.moduleLivreursActif()).isFalse();
        assertThat(response.moduleRestaurantsActif()).isTrue();
        assertThat(response.moduleEvenementielActif()).isTrue();
        assertThat(response.moduleConsommablesActif()).isFalse();
        verify(repository).save(parametres);
    }

    @Test
    void doitLeverUneExceptionLorsDeLaModificationSiParametresIntrouvables() {
        BoulangerieContext.setBoulangerieUuid(boulangerieUuid);

        ModifierParametresBoulangerieRequest request =
            new ModifierParametresBoulangerieRequest(
                LocalTime.of(7, 0),
                LocalTime.of(23, 0),
                null,
                null,
                null,
                null,
                1,
                false,
                false,
                false,
                false
            );

        when(repository.findByBoulangerieUuid(boulangerieUuid))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.modifier(request))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining(
                "Paramètres de la boulangerie introuvables"
            );

        verify(repository, never()).save(any());
    }

    private ParametresBoulangerie creerParametres() {
        return ParametresBoulangerie.builder()
            .uuid(UUID.randomUUID())
            .boulangerieUuid(boulangerieUuid)
            .heureOuverture(LocalTime.of(6, 0))
            .heureFermeture(LocalTime.of(22, 0))
            .heureDebutSolde(LocalTime.of(19, 0))
            .heureFinSolde(LocalTime.of(21, 0))
            .objectifYieldFarine(new BigDecimal("70.000"))
            .seuilAlerteEcartCaisse(new BigDecimal("3000.00"))
            .nbCaissesPhysiques(2)
            .moduleLivreursActif(true)
            .moduleRestaurantsActif(false)
            .moduleEvenementielActif(false)
            .moduleConsommablesActif(true)
            .build();
    }
}
