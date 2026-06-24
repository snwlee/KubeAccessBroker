package io.github.snwlee.accessbroker.audit;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.snwlee.accessbroker.domain.AuditEvent;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/** Parses Kubernetes audit webhook payloads (audit.k8s.io/v1 EventList). */
@Service
public class AuditService {

    private static final String DECISION_KEY = "authorization.k8s.io/decision";

    public List<AuditEvent> parse(JsonNode eventList) {
        List<AuditEvent> events = new ArrayList<>();
        for (JsonNode item : eventList.path("items")) {
            // record only the terminal stage to avoid duplicate rows per request
            String stage = item.path("stage").asText("");
            if (!stage.isEmpty() && !stage.equals("ResponseComplete")) {
                continue;
            }
            AuditEvent e = new AuditEvent();
            e.setUsername(item.path("user").path("username").asText("unknown"));
            e.setVerb(item.path("verb").asText(""));
            JsonNode objectRef = item.path("objectRef");
            e.setResource(objectRef.path("resource").asText(""));
            e.setNamespace(objectRef.path("namespace").asText(""));
            e.setDecision(item.path("annotations").path(DECISION_KEY).asText(""));
            e.setRequestTime(parseInstant(item.path("requestReceivedTimestamp").asText(null)));
            events.add(e);
        }
        return events;
    }

    private static Instant parseInstant(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
