package io.github.snwlee.accessbroker.rbac;

import static org.assertj.core.api.Assertions.assertThat;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.server.mock.EnableKubernetesMockClient;
import org.junit.jupiter.api.Test;

/** Uses fabric8's in-memory mock API server (crud=true) — no real cluster. */
@EnableKubernetesMockClient(crud = true)
class RbacManagerTest {

    static KubernetesClient client;

    @Test
    void createsServiceAccountAndRoleBindingThenDeletes() {
        RbacManager rbac = new RbacManager(client);

        rbac.ensureServiceAccount("demo", "user-alice");
        rbac.createRoleBinding("demo", "user-alice", "viewer", "kab-alice");

        assertThat(client.serviceAccounts().inNamespace("demo").withName("user-alice").get())
                .isNotNull();

        var binding = client.rbac().roleBindings().inNamespace("demo").withName("kab-alice").get();
        assertThat(binding).isNotNull();
        assertThat(binding.getRoleRef().getName()).isEqualTo("viewer");
        assertThat(binding.getSubjects().get(0).getName()).isEqualTo("user-alice");

        rbac.deleteRoleBinding("demo", "kab-alice");
        assertThat(client.rbac().roleBindings().inNamespace("demo").withName("kab-alice").get())
                .isNull();
    }

    @Test
    void ensureServiceAccountIsIdempotent() {
        RbacManager rbac = new RbacManager(client);
        rbac.ensureServiceAccount("demo", "user-bob");
        rbac.ensureServiceAccount("demo", "user-bob"); // must not throw
        assertThat(client.serviceAccounts().inNamespace("demo").withName("user-bob").get())
                .isNotNull();
    }
}
