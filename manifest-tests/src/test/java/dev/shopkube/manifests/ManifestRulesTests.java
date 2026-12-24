package dev.shopkube.manifests;

import java.util.stream.Stream;

import io.fabric8.kubernetes.api.model.Container;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/** House rules for our Deployments. These tests need no cluster and no Docker. */
class ManifestRulesTests {

    static Stream<Deployment> deployments() {
        return Manifests.all().stream()
                .filter(Deployment.class::isInstance).map(Deployment.class::cast);
    }

    @ParameterizedTest
    @MethodSource("deployments")
    void usesAFixedImageTag(Deployment deployment) {
        assertThat(app(deployment).getImage()).contains(":").doesNotEndWith(":latest");
    }

    @ParameterizedTest
    @MethodSource("deployments")
    void limitsMemoryAndRequestsTheSameAmount(Deployment deployment) {
        var resources = app(deployment).getResources();
        assertThat(resources.getLimits()).containsKey("memory");
        assertThat(resources.getRequests().get("memory"))
                .isEqualTo(resources.getLimits().get("memory"));
        assertThat(resources.getRequests()).containsKey("cpu");
    }

    @ParameterizedTest
    @MethodSource("deployments")
    void setsTheHeapSizeDeliberately(Deployment deployment) {
        assertThat(app(deployment).getEnv())
                .filteredOn(env -> env.getName().equals("JAVA_TOOL_OPTIONS"))
                .singleElement()
                .satisfies(env -> assertThat(env.getValue()).contains("-XX:MaxRAMPercentage="));
    }

    @ParameterizedTest
    @MethodSource("deployments")
    void probesPointToTheMatchingHealthGroup(Deployment deployment) {
        var container = app(deployment);
        assertThat(container.getReadinessProbe().getHttpGet().getPath()).endsWith("/readiness");
        assertThat(container.getStartupProbe()).isNotNull();
        if (container.getLivenessProbe() != null) {
            assertThat(container.getLivenessProbe().getHttpGet().getPath()).endsWith("/liveness");
        }
    }

    @ParameterizedTest
    @MethodSource("deployments")
    void selectorMatchesThePodLabels(Deployment deployment) {
        assertThat(deployment.getSpec().getTemplate().getMetadata().getLabels())
                .containsAllEntriesOf(deployment.getSpec().getSelector().getMatchLabels());
    }

    private static Container app(Deployment deployment) {
        return deployment.getSpec().getTemplate().getSpec().getContainers().getFirst();
    }
}
