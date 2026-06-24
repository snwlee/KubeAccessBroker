package io.github.snwlee.accessbroker.config;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BrokerProperties.class)
public class KubernetesClientConfig {

    /** In-cluster config when deployed as a pod; ~/.kube/config locally. */
    @Bean
    public KubernetesClient kubernetesClient() {
        return new KubernetesClientBuilder().build();
    }

    /** Injected so time-based logic (TTL, expiry) is testable. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
