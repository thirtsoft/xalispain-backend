package com.xalispain.utilisateur.application.service;

import com.xalispain.shared.exception.BusinessException;
import com.xalispain.utilisateur.application.dto.CreerRoleRequest;
import com.xalispain.utilisateur.domain.model.Role;
import com.xalispain.utilisateur.domain.model.TypeRole;
import com.xalispain.utilisateur.infrastructure.persistence.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {
    @Mock
    private RoleRepository repo;
    private RoleService service;

    @BeforeEach
    void setUp() {
        service = new RoleService(repo);
    }

    @Test
    void shouldCreateRole() {
        when(repo.existsByCode("BOULANGER")).thenReturn(false);
        Role saved = new Role();
        saved.setCode("BOULANGER");
        saved.setLibelle("Boulanger");
        when(repo.save(any(Role.class))).thenReturn(saved);
        var r = service.creer(new CreerRoleRequest(
            "BOULANGER",
            "Boulanger", TypeRole.ADMIN_BOULANGERIE)
        );
        assertThat(r.code()).isEqualTo("BOULANGER");
        verify(repo).save(any(Role.class));
    }

    @Test
    void shouldRejectDuplicate() {
        when(repo.existsByCode("BOULANGER")).thenReturn(true);
        assertThatThrownBy(() -> service.creer(new CreerRoleRequest(
            "BOULANGER",
            "Boulanger",
            TypeRole.ADMIN_BOULANGERIE)
        )).isInstanceOf(BusinessException.class);
        verify(repo, never()).save(any(Role.class));
    }
}
