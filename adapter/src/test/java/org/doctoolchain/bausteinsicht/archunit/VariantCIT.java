package org.doctoolchain.bausteinsicht.archunit;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraph;
import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraphEdge;
import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraphNode;
import org.doctoolchain.bausteinsicht.archunit.model.BausteinsichtModel;

/**
 * Happy-path integration test for Variant C, exercising both directions against the
 * {@code example-app} module:
 * <ul>
 *   <li>forward: real code checked against the Bausteinsicht JSONC model;</li>
 *   <li>reverse: real package dependency graph exported as codegraph JSON.</li>
 * </ul>
 */
class VariantCIT {

    private static final String BASE_PACKAGE = "com.acme";

    private JavaClasses classes;
    private BausteinsichtModel model;

    // The single Bausteinsicht model that also drives the `bausteinsicht` demo. The test
    // reads it straight from the example-app module, so model and code never drift apart;
    // -Dbausteinsicht.model overrides the location.
    private static final Path MODEL_PATH =
            Path.of(System.getProperty("bausteinsicht.model", "../example-app/architecture.jsonc"));

    @BeforeEach
    void setUp() {
        classes = new ClassFileImporter().importPackages(BASE_PACKAGE);
        model = ModelLoader.load(MODEL_PATH);
    }

    @Test
    void forward_realCodeConformsToModel() {
        // The example app follows api -> svc -> db, matching the model's relationships,
        // so the generated rules pass with no violations.
        BausteinsichtRules.check(model, classes);
    }

    @Test
    void reverse_exportsExpectedCodeGraph() throws Exception {
        CodeGraph graph = CodeGraphExporter.export(classes, BASE_PACKAGE);

        List<String> packageIds = graph.getNodes().stream().map(CodeGraphNode::getId).toList();
        assertThat(packageIds).contains(
                "com.acme.backend.api",
                "com.acme.backend.svc",
                "com.acme.backend.db");

        List<String> edgePairs = graph.getEdges().stream()
                .map(e -> e.getFrom() + " -> " + e.getTo())
                .toList();
        assertThat(edgePairs).contains(
                "com.acme.backend.api -> com.acme.backend.svc",
                "com.acme.backend.svc -> com.acme.backend.db");
        // api never depends on db directly (happy path).
        assertThat(edgePairs).doesNotContain("com.acme.backend.api -> com.acme.backend.db");

        CodeGraphEdge apiToSvc = graph.getEdges().stream()
                .filter(e -> e.getFrom().equals("com.acme.backend.api")
                        && e.getTo().equals("com.acme.backend.svc"))
                .findFirst()
                .orElseThrow();
        assertThat(apiToSvc.getWeight()).isGreaterThan(0);
        assertThat(apiToSvc.getExamples()).isNotEmpty();

        // The graph serializes to JSON at a fixed, discoverable path (the reverse contract
        // Bausteinsicht ingests): `bausteinsicht import-graph adapter/target/codegraph.json`
        // works after `./mvnw verify`. -Dcodegraph.out overrides the location.
        Path out = Path.of(System.getProperty("codegraph.out", "target/codegraph.json"));
        if (out.getParent() != null) {
            Files.createDirectories(out.getParent());
        }
        CodeGraphExporter.writeJson(graph, out);
        assertThat(Files.size(out)).isGreaterThan(0);
    }
}
