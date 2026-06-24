package io.github.snwlee.accessbroker.audit;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.snwlee.accessbroker.domain.AuditEvent;
import java.util.List;
import org.junit.jupiter.api.Test;

class AuditServiceTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final AuditService service = new AuditService();

    @Test
    void parsesAllowAndForbidEvents() throws Exception {
        String json = """
                {"kind":"EventList","items":[
                  {"stage":"ResponseComplete","verb":"get","user":{"username":"user-alice"},
                   "objectRef":{"resource":"pods","namespace":"demo"},
                   "annotations":{"authorization.k8s.io/decision":"allow"},
                   "requestReceivedTimestamp":"2026-01-01T00:00:00Z"},
                  {"stage":"ResponseComplete","verb":"delete","user":{"username":"user-alice"},
                   "objectRef":{"resource":"pods","namespace":"demo"},
                   "annotations":{"authorization.k8s.io/decision":"forbid"},
                   "requestReceivedTimestamp":"2026-01-01T00:01:00Z"}
                ]}""";

        List<AuditEvent> events = service.parse(mapper.readTree(json));

        assertThat(events).hasSize(2);
        assertThat(events.get(0).getUsername()).isEqualTo("user-alice");
        assertThat(events.get(0).getVerb()).isEqualTo("get");
        assertThat(events.get(0).getResource()).isEqualTo("pods");
        assertThat(events.get(0).getDecision()).isEqualTo("allow");
        assertThat(events.get(1).getDecision()).isEqualTo("forbid");
    }

    @Test
    void skipsNonTerminalStages() throws Exception {
        String json = """
                {"items":[
                  {"stage":"RequestReceived","verb":"get","user":{"username":"x"}},
                  {"stage":"ResponseComplete","verb":"list","user":{"username":"y"},
                   "objectRef":{"resource":"services","namespace":"demo"},
                   "annotations":{"authorization.k8s.io/decision":"allow"}}
                ]}""";

        List<AuditEvent> events = service.parse(mapper.readTree(json));

        assertThat(events).hasSize(1);
        assertThat(events.get(0).getUsername()).isEqualTo("y");
    }
}
