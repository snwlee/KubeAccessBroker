package io.github.snwlee.accessbroker.domain;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrantRepository extends JpaRepository<Grant, Long> {

    /** Active grants whose TTL has passed — candidates for auto-revocation. */
    List<Grant> findByStatusAndExpiresAtBefore(String status, Instant cutoff);
}
