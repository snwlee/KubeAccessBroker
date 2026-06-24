package io.github.snwlee.accessbroker.audit;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.snwlee.accessbroker.domain.AuditEventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Backend for the apiserver's audit webhook. Receives EventList batches. */
@RestController
public class AuditWebhookController {

    private final AuditService auditService;
    private final AuditEventRepository repo;

    public AuditWebhookController(AuditService auditService, AuditEventRepository repo) {
        this.auditService = auditService;
        this.repo = repo;
    }

    @PostMapping("/audit/webhook")
    @ResponseStatus(HttpStatus.OK)
    public void receive(@RequestBody JsonNode body) {
        repo.saveAll(auditService.parse(body));
    }
}
