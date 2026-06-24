package io.github.snwlee.accessbroker.rbac;

import io.fabric8.kubernetes.api.model.ServiceAccount;
import io.fabric8.kubernetes.api.model.ServiceAccountBuilder;
import io.fabric8.kubernetes.api.model.rbac.RoleBinding;
import io.fabric8.kubernetes.api.model.rbac.RoleBindingBuilder;
import io.fabric8.kubernetes.api.model.rbac.RoleRefBuilder;
import io.fabric8.kubernetes.api.model.rbac.SubjectBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Component;

/** Thin, idempotent wrapper over fabric8 for the RBAC objects we manage. */
@Component
public class RbacManager {

    private final KubernetesClient client;

    public RbacManager(KubernetesClient client) {
        this.client = client;
    }

    public void ensureServiceAccount(String namespace, String name) {
        ServiceAccount sa = new ServiceAccountBuilder()
                .withNewMetadata()
                .withName(name)
                .withNamespace(namespace)
                .endMetadata()
                .build();
        var resource = client.serviceAccounts().inNamespace(namespace).resource(sa);
        if (resource.get() == null) {
            resource.create();
        }
    }

    public void createRoleBinding(
            String namespace, String serviceAccount, String clusterRole, String bindingName) {
        RoleBinding rb = new RoleBindingBuilder()
                .withNewMetadata()
                .withName(bindingName)
                .withNamespace(namespace)
                .endMetadata()
                .withRoleRef(new RoleRefBuilder()
                        .withApiGroup("rbac.authorization.k8s.io")
                        .withKind("ClusterRole")
                        .withName(clusterRole)
                        .build())
                .addToSubjects(new SubjectBuilder()
                        .withKind("ServiceAccount")
                        .withName(serviceAccount)
                        .withNamespace(namespace)
                        .build())
                .build();
        var resource = client.rbac().roleBindings().inNamespace(namespace).resource(rb);
        if (resource.get() == null) {
            resource.create();
        } else {
            resource.update();
        }
    }

    public void deleteRoleBinding(String namespace, String bindingName) {
        client.rbac().roleBindings().inNamespace(namespace).withName(bindingName).delete();
    }
}
