package dev.shopkube.catalog;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.assertj.core.api.Assertions.assertThat;

/** Mimics what Kubernetes does with a mounted Secret and a mounted ConfigMap. */
class ConfigTreeTests {

    @TempDir
    Path mount;

    @Test
    void readsASecretMountedAsFiles() throws Exception {
        // Kubernetes mounts files through a "..data" symlink, so we do the same
        Path data = Files.createDirectory(mount.resolve("..2026_12_24"));
        Files.writeString(data.resolve("catalog.partner-api-key"), "s3cret\n");
        Files.createSymbolicLink(mount.resolve("..data"), data);
        Files.createSymbolicLink(mount.resolve("catalog.partner-api-key"),
                mount.resolve("..data/catalog.partner-api-key"));

        try (var context = run("--spring.config.import=configtree:" + mount + "/")) {
            var catalog = context.getBean(CatalogProperties.class);
            assertThat(catalog.partnerApiKey()).isEqualTo("s3cret");
        }
    }

    @Test
    void anExternalFileReplacesThePackagedProductList() throws Exception {
        Files.writeString(mount.resolve("application.yaml"), """
                catalog:
                  source: configmap
                  products:
                    - {sku: CAP-01, name: Helm cap, price: 18.00}
                """);

        try (var context = run("--spring.config.additional-location=" + mount + "/")) {
            var catalog = context.getBean(CatalogProperties.class);
            assertThat(catalog.source()).isEqualTo("configmap");
            assertThat(catalog.products()).extracting("sku").containsExactly("CAP-01");
        }
    }

    private static org.springframework.context.ConfigurableApplicationContext run(String... args) {
        return new SpringApplicationBuilder(CatalogApplication.class)
                .web(WebApplicationType.NONE).run(args);
    }
}
