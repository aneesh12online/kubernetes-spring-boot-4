package dev.shopkube.manifests;

import io.fabric8.kubernetes.api.model.NamespaceBuilder;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.k3s.K3sContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/** Lets a real API server check every manifest, without starting a single pod. */
@Testcontainers
class ManifestsOnK3sTests {

    @Container
    static final K3sContainer k3s = new K3sContainer(
            DockerImageName.parse("rancher/k3s:v1.35.2-k3s1"));

    @Test
    void theApiServerAcceptsEveryManifest() {
        try (KubernetesClient client = client()) {
            client.namespaces().resource(new NamespaceBuilder()
                    .withNewMetadata().withName("shopkube").endMetadata().build()).create();

            // The Gateway API is not part of a plain cluster, so those objects are left out
            var manifests = Manifests.all().stream()
                    .filter(o -> !o.getApiVersion().startsWith("gateway.networking.k8s.io"))
                    .toList();

            assertThat(manifests).hasSizeGreaterThan(20);
            for (var manifest : manifests) {
                assertThatCode(() -> client.resource(manifest)
                        .dryRun().forceConflicts().serverSideApply())
                        .as("%s %s", manifest.getKind(), manifest.getMetadata().getName())
                        .doesNotThrowAnyException();
            }
        }
    }

    private static KubernetesClient client() {
        return new KubernetesClientBuilder()
                .withConfig(Config.fromKubeconfig(k3s.getKubeConfigYaml())).build();
    }
}
