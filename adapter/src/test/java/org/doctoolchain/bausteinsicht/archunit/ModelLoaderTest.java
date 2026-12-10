package org.doctoolchain.bausteinsicht.archunit;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.doctoolchain.bausteinsicht.archunit.model.BausteinsichtModel;
import org.doctoolchain.bausteinsicht.archunit.model.Element;

/**
 * Unit tests for reading a real, nested Bausteinsicht model: the loader flattens the
 * element tree to dotted ids (so relationships resolve) and ignores the sections the
 * adapter does not consume (specification, views, toBe, …).
 */
class ModelLoaderTest {

    @Test
    void flattensNestedModelToDottedIds() {
        String jsonc = """
                {
                  "specification": { "elements": { "system": {"notation":"System"}, "layer": {"notation":"Layer"} },
                                     "relationships": { "uses": {"notation":"uses"} } },
                  "model": {
                    "backend": { "kind":"system", "title":"Backend", "children": {
                      "api": { "kind":"layer", "title":"API", "codeMapping": {"packages":["com.acme.backend.api"]} },
                      "svc": { "kind":"layer", "title":"Service", "codeMapping": {"packages":["com.acme.backend.svc"]} },
                      "db":  { "kind":"layer", "title":"Data", "codeMapping": {"packages":["com.acme.backend.db"]} }
                    }}
                  },
                  "relationships": [
                    { "from":"backend.api", "to":"backend.svc", "kind":"uses" },
                    { "from":"backend.svc", "to":"backend.db", "kind":"uses" }
                  ],
                  "views": { "layers": { "title":"Schichten", "scope":"backend", "include":["backend.*"] } },
                  "toBe": { "elements": {}, "relationships": [] },
                }
                """;
        BausteinsichtModel model = ModelLoader.load(new ByteArrayInputStream(jsonc.getBytes(StandardCharsets.UTF_8)));

        Map<String, Element> flat = model.flatModel();
        assertThat(flat).containsKeys("backend", "backend.api", "backend.svc", "backend.db");
        assertThat(flat.get("backend.api").packages()).containsExactly("com.acme.backend.api");
        assertThat(flat.get("backend.svc").packages()).containsExactly("com.acme.backend.svc");
        assertThat(flat.get("backend.db").packages()).containsExactly("com.acme.backend.db");
        // The container element carries no codeMapping and contributes no packages.
        assertThat(flat.get("backend").packages()).isEmpty();

        assertThat(model.getRelationships()).hasSize(2);
        assertThat(model.getRelationships().get(0).getFrom()).isEqualTo("backend.api");
        assertThat(model.getRelationships().get(0).getTo()).isEqualTo("backend.svc");
        assertThat(model.getRelationships().get(0).getKind()).isEqualTo("uses");
    }

    @Test
    void keepsFlatModelWorking() {
        String jsonc = """
                { "model": {
                    "backend.api": { "kind":"layer", "title":"API", "codeMapping": {"packages":["com.acme.backend.api"]} }
                } }
                """;
        BausteinsichtModel model = ModelLoader.load(new ByteArrayInputStream(jsonc.getBytes(StandardCharsets.UTF_8)));

        Map<String, Element> flat = model.flatModel();
        assertThat(flat).containsOnlyKeys("backend.api");
        assertThat(flat.get("backend.api").packages()).containsExactly("com.acme.backend.api");
    }
}
