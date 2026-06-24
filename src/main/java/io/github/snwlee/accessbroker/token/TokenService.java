package io.github.snwlee.accessbroker.token;

import io.fabric8.kubernetes.api.model.authentication.TokenRequest;
import io.fabric8.kubernetes.api.model.authentication.TokenRequestBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Service;

/** Brokers short-lived ServiceAccount tokens via the TokenRequest API and
 * renders a ready-to-use kubeconfig — the K8s-native analogue of STS creds. */
@Service
public class TokenService {

    private final KubernetesClient client;

    public TokenService(KubernetesClient client) {
        this.client = client;
    }

    /** Request a TTL-bounded, audience-scoped token for a ServiceAccount. */
    public String issueToken(String namespace, String serviceAccount, long ttlSeconds) {
        TokenRequest request = new TokenRequestBuilder()
                .withNewSpec()
                .withExpirationSeconds(ttlSeconds)
                .withAudiences("api")
                .endSpec()
                .build();
        TokenRequest result = client.serviceAccounts()
                .inNamespace(namespace)
                .withName(serviceAccount)
                .tokenRequest(request);
        return result.getStatus().getToken();
    }

    public String serverUrl() {
        return client.getMasterUrl().toString();
    }

    /** Build a kubeconfig string for the issued token (pure / testable). */
    public static String kubeconfig(
            String server, String namespace, String serviceAccount, String token) {
        return """
                apiVersion: v1
                kind: Config
                clusters:
                - name: kube-access-broker
                  cluster:
                    server: %s
                    insecure-skip-tls-verify: true
                users:
                - name: %s
                  user:
                    token: %s
                contexts:
                - name: %s@kube-access-broker
                  context:
                    cluster: kube-access-broker
                    namespace: %s
                    user: %s
                current-context: %s@kube-access-broker
                """
                .formatted(
                        server, serviceAccount, token,
                        serviceAccount, namespace, serviceAccount, serviceAccount);
    }
}
