package io.github.snwlee.accessbroker.token;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TokenServiceTest {

    @Test
    void buildsValidKubeconfig() {
        String kc = TokenService.kubeconfig(
                "https://127.0.0.1:6443", "demo", "user-alice", "TOKEN123");

        assertThat(kc).contains("server: https://127.0.0.1:6443");
        assertThat(kc).contains("token: TOKEN123");
        assertThat(kc).contains("namespace: demo");
        assertThat(kc).contains("name: user-alice");
        assertThat(kc).contains("current-context: user-alice@kube-access-broker");
    }
}
