package io.github.snwlee.accessbroker.audit;

import io.github.snwlee.accessbroker.domain.AuditEvent;
import io.github.snwlee.accessbroker.domain.AuditEventRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditQueryController {

    private final AuditEventRepository repo;

    public AuditQueryController(AuditEventRepository repo) {
        this.repo = repo;
    }

    /** "Who did what" — filter kubectl activity by user / namespace / verb. */
    @GetMapping
    public List<AuditEvent> query(
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String namespace,
            @RequestParam(required = false) String verb,
            @RequestParam(defaultValue = "100") int limit) {
        int capped = Math.min(Math.max(limit, 1), 500);
        return repo.search(user, namespace, verb, PageRequest.of(0, capped));
    }
}
