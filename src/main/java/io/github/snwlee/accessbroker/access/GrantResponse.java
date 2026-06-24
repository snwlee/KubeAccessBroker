package io.github.snwlee.accessbroker.access;

import io.github.snwlee.accessbroker.domain.Grant;
import java.time.Instant;

public record GrantResponse(
        Long id,
        String username,
        String namespace,
        String role,
        String serviceAccount,
        Instant expiresAt,
        String status) {

    public static GrantResponse from(Grant g) {
        return new GrantResponse(
                g.getId(),
                g.getUsername(),
                g.getNamespace(),
                g.getRole(),
                g.getServiceAccount(),
                g.getExpiresAt(),
                g.getStatus());
    }
}
