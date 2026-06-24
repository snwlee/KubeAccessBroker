package io.github.snwlee.accessbroker.access;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.snwlee.accessbroker.config.BrokerProperties;
import io.github.snwlee.accessbroker.domain.Grant;
import io.github.snwlee.accessbroker.domain.GrantRepository;
import io.github.snwlee.accessbroker.rbac.RbacManager;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class AccessServiceTest {

    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);

    private AccessService newService(RbacManager rbac, GrantRepository repo) {
        BrokerProperties props = new BrokerProperties(); // allowed: viewer, editor; ttl 900
        return new AccessService(rbac, repo, props, clock);
    }

    @Test
    void rejectsDisallowedRole() {
        AccessService svc = newService(mock(RbacManager.class), mock(GrantRepository.class));
        assertThatThrownBy(() -> svc.grant("alice", "demo", "admin", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void grantCreatesRbacAndPersistsWithTtl() {
        RbacManager rbac = mock(RbacManager.class);
        GrantRepository repo = mock(GrantRepository.class);
        when(repo.save(any(Grant.class))).thenAnswer(returnsFirstArg());

        AccessService svc = newService(rbac, repo);
        Grant g = svc.grant("Alice", "demo", "viewer", 300L);

        assertThat(g.getServiceAccount()).isEqualTo("user-alice"); // slugified + prefixed
        assertThat(g.getStatus()).isEqualTo("active");
        assertThat(g.getExpiresAt()).isEqualTo(now.plusSeconds(300));

        verify(rbac).ensureServiceAccount("demo", "user-alice");
        verify(rbac).createRoleBinding("demo", "user-alice", "viewer", g.getRoleBindingName());
    }

    @Test
    void revokeDeletesBindingAndMarksRevoked() {
        RbacManager rbac = mock(RbacManager.class);
        GrantRepository repo = mock(GrantRepository.class);

        Grant existing = new Grant();
        existing.setNamespace("demo");
        existing.setRoleBindingName("kab-alice-demo-viewer");
        existing.setStatus("active");
        when(repo.findById(1L)).thenReturn(java.util.Optional.of(existing));
        when(repo.save(any(Grant.class))).thenAnswer(returnsFirstArg());

        AccessService svc = newService(rbac, repo);
        svc.revoke(1L);

        verify(rbac).deleteRoleBinding("demo", "kab-alice-demo-viewer");
        assertThat(existing.getStatus()).isEqualTo("revoked");
    }
}
