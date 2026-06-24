package io.github.snwlee.accessbroker.reconcile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.snwlee.accessbroker.domain.Grant;
import io.github.snwlee.accessbroker.domain.GrantRepository;
import io.github.snwlee.accessbroker.rbac.RbacManager;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExpiryReconcilerTest {

    private final Clock clock =
            Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void revokesExpiredGrantsAndMarksExpired() {
        GrantRepository repo = mock(GrantRepository.class);
        RbacManager rbac = mock(RbacManager.class);

        Grant expired = new Grant();
        expired.setNamespace("demo");
        expired.setRoleBindingName("kab-alice-demo-viewer");
        expired.setStatus("active");

        when(repo.findByStatusAndExpiresAtBefore(eq("active"), any()))
                .thenReturn(List.of(expired));

        ExpiryReconciler reconciler = new ExpiryReconciler(repo, rbac, clock);
        int revoked = reconciler.reconcile();

        assertThat(revoked).isEqualTo(1);
        assertThat(expired.getStatus()).isEqualTo("expired");
        verify(rbac).deleteRoleBinding("demo", "kab-alice-demo-viewer");
    }

    @Test
    void doesNothingWhenNoExpiredGrants() {
        GrantRepository repo = mock(GrantRepository.class);
        RbacManager rbac = mock(RbacManager.class);
        when(repo.findByStatusAndExpiresAtBefore(eq("active"), any())).thenReturn(List.of());

        ExpiryReconciler reconciler = new ExpiryReconciler(repo, rbac, clock);
        assertThat(reconciler.reconcile()).isZero();
    }
}
