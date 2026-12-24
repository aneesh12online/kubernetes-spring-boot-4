package dev.shopkube.manifests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import io.fabric8.kubernetes.api.model.HasMetadata;
import io.fabric8.kubernetes.client.utils.Serialization;

final class Manifests {

    static final Path DIR = Path.of("..", "k8s");

    private Manifests() {
    }

    /** Every object in k8s/*.yaml, in file order. */
    static List<HasMetadata> all() {
        try (var files = Files.list(DIR)) {
            return files.filter(f -> f.toString().endsWith(".yaml")).sorted()
                    .flatMap(f -> read(f).stream()).toList();
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static List<HasMetadata> read(Path file) {
        try (var in = Files.newInputStream(file)) {
            Object loaded = Serialization.unmarshal(in);
            return loaded instanceof List<?> many
                    ? many.stream().map(HasMetadata.class::cast).toList()
                    : List.of((HasMetadata) loaded);
        }
        catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
