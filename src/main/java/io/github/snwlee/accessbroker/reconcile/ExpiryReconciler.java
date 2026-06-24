package io.github.snwlee.accessbroker.reconcile;

import io.github.snwlee.accessbroker.domain.Grant;
import io.github.snwlee.accessbroker.domain.GrantRepository;
import io.github.snwlee.accessbroker.rbac.RbacManager;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Periodically revokes the RoleBinding of any active grant whose TTL has passed. */
@Component
public class ExpiryReconciler {

    private static final Logger log = LoggerFactory.getLogger(ExpiryReconciler.class);

    private final GrantRepository grants;
    private final RbacManager rbac;
    private final Clock clock;

    public ExpiryReconciler(GrantRepository grants, RbacManager rbac, Clock clock) {
        this.grants = grants;
        this.rbac = rbac;
        this.clock = clock;
    }

    @Scheduled(fixedRateString = "${broker.reconcile-interval-ms}")
    public void scheduledReconcile() {
        int revoked = reconcile();
        if (revoked > 0) {
            log.info("reconciler revoked {} expired grant(s)", revoked);
        }
    }

    @Transactional
    public int reconcile() {
        List<Grant> expired =
                grants.findByStatusAndExpiresAtBefore("active", clock.instant());
        for (Grant g : expired) {
            rbac.deleteRoleBinding(g.getNamespace(), g.getRoleBindingName());
            g.setStatus("expired");
        }
        grants.saveAll(expired);
        return expired.size();
    }
}
