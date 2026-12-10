package com.acme;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import org.doctoolchain.bausteinsicht.archunit.BausteinsichtRules;
import org.doctoolchain.bausteinsicht.archunit.CodeGraphExporter;
import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraph;

/**
 * Governs this application with the Bausteinsicht model next to it
 * ({@code architecture.jsonc}), using the Bausteinsicht ArchUnit adapter as an ordinary
 * test dependency — the way a real project would.
 *
 * <ul>
 *   <li><b>reverse:</b> the real package dependency graph is always exported to
 *       {@code target/codegraph.json} first, so {@code bausteinsicht import-graph} has an
 *       asIs snapshot even when the forward check below fails (the drift case);</li>
 *   <li><b>forward:</b> the code must conform to the model's relationships.</li>
 * </ul>
 */
class ArchitectureTest {

    private static final String BASE_PACKAGE = "com.acme";
    private static final Path MODEL = Paths.get("architecture.jsonc");
    private static final Path CODEGRAPH = Paths.get("target", "codegraph.json");

    @Test
    void codeFollowsArchitectureModel() throws Exception {
        JavaClasses classes = new ClassFileImporter().importPackages(BASE_PACKAGE);

        // Reverse first and unconditionally: export the real code graph so the asIs
        // snapshot exists for `bausteinsicht import-graph` / `diff` regardless of the
        // forward result (a drift must still be inspectable).
        CodeGraph graph = CodeGraphExporter.export(classes, BASE_PACKAGE);
        if (CODEGRAPH.getParent() != null) {
            Files.createDirectories(CODEGRAPH.getParent());
        }
        CodeGraphExporter.writeJson(graph, CODEGRAPH);

        // Forward: the real code must only depend as the Bausteinsicht model allows.
        BausteinsichtRules.check(MODEL, classes);
    }
}
