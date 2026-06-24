package io.github.snwlee.accessbroker.access;

import io.github.snwlee.accessbroker.config.BrokerProperties;
import io.github.snwlee.accessbroker.domain.Grant;
import io.github.snwlee.accessbroker.domain.GrantRepository;
import io.github.snwlee.accessbroker.rbac.RbacManager;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues and revokes per-user access: ServiceAccount + RoleBinding + grant record. */
@Service
public class AccessService {

    private final RbacManager rbac;
    private final GrantRepository grants;
    private final BrokerProperties props;
    private final Clock clock;

    public AccessService(
            RbacManager rbac,
            GrantRepository grants,
            BrokerProperties props,
            Clock clock) {
        this.rbac = rbac;
        this.grants = grants;
        this.props = props;
        this.clock = clock;
    }

    @Transactional
    public Grant grant(String username, String namespace, String role, Long ttlSeconds) {
        if (!props.getAllowedRoles().contains(role)) {
            throw new IllegalArgumentException(
                    "role not allowed: " + role + " (allowed: " + props.getAllowedRoles() + ")");
        }
        long ttl = ttlSeconds != null ? ttlSeconds : props.getDefaultTtlSeconds();
        String slug = slug(username);
        String serviceAccount = "user-" + slug;
        String bindingName = "kab-" + slug + "-" + namespace + "-" + role;

        rbac.ensureServiceAccount(namespace, serviceAccount);
        rbac.createRoleBinding(namespace, serviceAccount, role, bindingName);

        Grant g = new Grant();
        g.setUsername(username);
        g.setNamespace(namespace);
        g.setRole(role);
        g.setServiceAccount(serviceAccount);
        g.setRoleBindingName(bindingName);
        g.setExpiresAt(clock.instant().plusSeconds(ttl));
        g.setStatus("active");
        return grants.save(g);
    }

    @Transactional
    public void revoke(Long id) {
        Grant g = grants.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("grant not found: " + id));
        rbac.deleteRoleBinding(g.getNamespace(), g.getRoleBindingName());
        g.setStatus("revoked");
        grants.save(g);
    }

    /** RFC 1123-ish name from a username (lowercase alphanumeric + dashes). */
    static String slug(String username) {
        return username.toLowerCase().replaceAll("[^a-z0-9-]", "-");
    }
}
