package io.github.snwlee.accessbroker.domain;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    @Query("""
            select a from AuditEvent a
            where (:user is null or a.username = :user)
              and (:namespace is null or a.namespace = :namespace)
              and (:verb is null or a.verb = :verb)
            order by a.requestTime desc nulls last
            """)
    List<AuditEvent> search(
            @Param("user") String user,
            @Param("namespace") String namespace,
            @Param("verb") String verb,
            Pageable pageable);
}
