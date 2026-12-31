package com.xalispain.boulangerie;

import com.xalispain.boulangerie.application.dto.BoulangerieListResponse;
import com.xalispain.boulangerie.application.dto.BoulangerieResponse;
import com.xalispain.boulangerie.application.dto.CreerBoulangerieRequest;
import com.xalispain.boulangerie.application.dto.ModifierBoulangerieRequest;
import com.xalispain.boulangerie.application.service.BoulangerieService;
import com.xalispain.boulangerie.domain.model.Boulangerie;
import com.xalispain.boulangerie.infrastructure.persistence.BoulangerieRepository;
import com.xalispain.referentiel.application.external.ReferentielRestService;
import com.xalispain.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoulangerieServiceTest {

    @Mock
    private BoulangerieRepository repository;

    @Mock
    private ReferentielRestService referentielService;

    @InjectMocks
    private BoulangerieService service;

    @Test
    void doitAjouterUneBoulangerie() {
        UUID paysUuid = UUID.randomUUID();
        UUID regionUuid = UUID.randomUUID();
        UUID deviseUuid = UUID.randomUUID();
        UUID boulangerieUuid = UUID.randomUUID();

        CreerBoulangerieRequest request = new CreerBoulangerieRequest(
            "Boulangerie Test",
            "Boulangerie Test SARL",
            "NIF123",
            "RC123",
            "771234567",
            "test@boulangerie.sn",
            "Dakar",
            "Dakar",
            paysUuid,
            regionUuid,
            deviseUuid,
            new BigDecimal("18.00")
        );

        Boulangerie saved = Boulangerie.builder()
            .uuid(boulangerieUuid)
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

        when(repository.save(any(Boulangerie.class))).thenReturn(saved);

        BoulangerieResponse response = service.ajouter(request);

        assertThat(response).isNotNull();
        assertThat(response.uuid()).isEqualTo(boulangerieUuid);
        assertThat(response.nom()).isEqualTo("Boulangerie Test");
        assertThat(response.paysUuid()).isEqualTo(paysUuid);
        assertThat(response.regionUuid()).isEqualTo(regionUuid);
        assertThat(response.deviseUuid()).isEqualTo(deviseUuid);
        assertThat(response.tauxTva()).isEqualByComparingTo("18.00");

        verify(referentielService).verifierPaysExiste(paysUuid);
        verify(referentielService).verifierRegionExiste(regionUuid);
        verify(referentielService).verifierDeviseExiste(deviseUuid);
        verify(repository).save(any(Boulangerie.class));
    }

    @Test
    void doitAjouterUneBoulangerieSansRegion() {
        UUID paysUuid = UUID.randomUUID();
        UUID deviseUuid = UUID.randomUUID();

        CreerBoulangerieRequest request = new CreerBoulangerieRequest(
            "Boulangerie Test",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            paysUuid,
            null,
            deviseUuid,
            null
        );

        Boulangerie saved = Boulangerie.builder()
            .uuid(UUID.randomUUID())
            .nom(request.nom())
            .paysUuid(paysUuid)
            .deviseUuid(deviseUuid)
            .build();

        when(repository.save(any(Boulangerie.class))).thenReturn(saved);

        service.ajouter(request);

        verify(referentielService).verifierPaysExiste(paysUuid);
        verify(referentielService).verifierDeviseExiste(deviseUuid);
        verify(referentielService, never()).verifierRegionExiste(any());

        verify(repository).save(any(Boulangerie.class));
    }

    @Test
    void doitModifierUneBoulangerie() {
        UUID uuid = UUID.randomUUID();
        UUID paysUuid = UUID.randomUUID();
        UUID regionUuid = UUID.randomUUID();
        UUID deviseUuid = UUID.randomUUID();

        Boulangerie boulangerie = Boulangerie.builder()
            .uuid(uuid)
            .nom("Ancien nom")
            .build();

        ModifierBoulangerieRequest request = new ModifierBoulangerieRequest(
            "Nouveau nom",
            "Nouvelle raison sociale",
            "NIF456",
            "RC456",
            "779999999",
            "nouveau@test.sn",
            "Nouvelle adresse",
            "Thiès",
            paysUuid,
            regionUuid,
            deviseUuid,
            new BigDecimal("20.00")
        );

        when(repository.findByUuid(uuid)).thenReturn(Optional.of(boulangerie));
        when(repository.save(any(Boulangerie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BoulangerieResponse response = service.modifier(uuid, request);

        assertThat(response.uuid()).isEqualTo(uuid);
        assertThat(response.nom()).isEqualTo("Nouveau nom");
        assertThat(response.raisonSociale()).isEqualTo("Nouvelle raison sociale");
        assertThat(response.ville()).isEqualTo("Thiès");
        assertThat(response.paysUuid()).isEqualTo(paysUuid);
        assertThat(response.regionUuid()).isEqualTo(regionUuid);
        assertThat(response.deviseUuid()).isEqualTo(deviseUuid);
        assertThat(response.tauxTva()).isEqualByComparingTo("20.00");

        verify(referentielService).verifierPaysExiste(paysUuid);
        verify(referentielService).verifierRegionExiste(regionUuid);
        verify(referentielService).verifierDeviseExiste(deviseUuid);
        verify(repository).save(boulangerie);
    }

    @Test
    void doitRechercherUneBoulangerieParUuid() {
        UUID uuid = UUID.randomUUID();

        Boulangerie boulangerie = Boulangerie.builder()
            .uuid(uuid)
            .nom("Boulangerie Test")
            .build();

        when(repository.findByUuid(uuid)).thenReturn(Optional.of(boulangerie));

        BoulangerieResponse response = service.rechercher(uuid);

        assertThat(response.uuid()).isEqualTo(uuid);
        assertThat(response.nom()).isEqualTo("Boulangerie Test");

        verify(repository).findByUuid(uuid);
    }

    @Test
    void doitLeverUneExceptionSiBoulangerieIntrouvable() {
        UUID uuid = UUID.randomUUID();

        when(repository.findByUuid(uuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.rechercher(uuid))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Boulangerie introuvable")
            .hasMessageContaining(uuid.toString());
    }

    @Test
    void doitRechercherAvecLesFiltres() {
        UUID regionUuid = UUID.randomUUID();

        Boulangerie boulangerie = Boulangerie.builder()
            .uuid(UUID.randomUUID())
            .nom("Boulangerie Test")
            .raisonSociale("Test SARL")
            .regionUuid(regionUuid)
            .deviseUuid(UUID.randomUUID())
            .build();

        PageRequest pageable = PageRequest.of(0, 10);

        when(repository.rechercher(
            eq("Boulangerie"),
            eq("Test SARL"),
            eq(regionUuid),
            eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(boulangerie)));

        when(referentielService.recupererRegionLibelle(regionUuid))
            .thenReturn("Dakar");

        when(referentielService.recupererDeviseLibelle(boulangerie.getDeviseUuid()))
            .thenReturn("Franc CFA BCEAO");

        Page<BoulangerieListResponse> result = service.rechercher(
            "  Boulangerie  ", "  Test SARL  ", regionUuid, pageable
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().uuid()).isEqualTo(boulangerie.getUuid());
        assertThat(result.getContent().getFirst().region()).isEqualTo("Dakar");
        assertThat(result.getContent().getFirst().devise()).isEqualTo("Franc CFA BCEAO");

        verify(repository).rechercher("Boulangerie", "Test SARL", regionUuid, pageable
        );
    }

    @Test
    void doitTransformerLesFiltresVidesEnNull() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(repository.rechercher(null, null, null, pageable))
            .thenReturn(Page.empty());

        Page<BoulangerieListResponse> result = service.rechercher(
            "   ",
            "",
            null,
            pageable
        );

        assertThat(result).isEmpty();

        verify(repository).rechercher(null, null, null, pageable);
    }

    @Test
    void doitValiderLesReferentielsLorsDeLaModification() {
        UUID uuid = UUID.randomUUID();
        UUID paysUuid = UUID.randomUUID();
        UUID regionUuid = UUID.randomUUID();
        UUID deviseUuid = UUID.randomUUID();

        Boulangerie boulangerie = Boulangerie.builder()
            .uuid(uuid)
            .build();

        ModifierBoulangerieRequest request = new ModifierBoulangerieRequest(
            "Test",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            paysUuid,
            regionUuid,
            deviseUuid,
            null
        );

        when(repository.findByUuid(uuid)).thenReturn(Optional.of(boulangerie));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.modifier(uuid, request);

        verify(referentielService).verifierPaysExiste(paysUuid);
        verify(referentielService).verifierRegionExiste(regionUuid);
        verify(referentielService).verifierDeviseExiste(deviseUuid);
    }

    @Test
    void doitRetournerUnePageVideSansAppelerLeReferentiel() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(repository.rechercher(null, null, null, pageable))
            .thenReturn(Page.empty());

        Page<BoulangerieListResponse> result = service.rechercher(
            null,
            null,
            null,
            pageable
        );

        assertThat(result).isEmpty();

        verifyNoInteractions(referentielService);
    }
}
