package io.github.snwlee.accessbroker.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "broker")
public class BrokerProperties {

    /** Default TTL applied to grants/tokens when the request omits one. */
    private long defaultTtlSeconds = 900;

    /** Reconciler interval for revoking expired grants. */
    private long reconcileIntervalMs = 60000;

    /** ClusterRoles a grant is allowed to bind to. */
    private List<String> allowedRoles = List.of("viewer", "editor");

    public long getDefaultTtlSeconds() {
        return defaultTtlSeconds;
    }

    public void setDefaultTtlSeconds(long defaultTtlSeconds) {
        this.defaultTtlSeconds = defaultTtlSeconds;
    }

    public long getReconcileIntervalMs() {
        return reconcileIntervalMs;
    }

    public void setReconcileIntervalMs(long reconcileIntervalMs) {
        this.reconcileIntervalMs = reconcileIntervalMs;
    }

    public List<String> getAllowedRoles() {
        return allowedRoles;
    }

    public void setAllowedRoles(List<String> allowedRoles) {
        this.allowedRoles = allowedRoles;
    }
}
