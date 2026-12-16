package org.doctoolchain.bausteinsicht.archunit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
        String jsonc =
                "{\n"
                + "  \"specification\": { \"elements\": { \"system\": {\"notation\":\"System\"}, \"container\": {\"notation\":\"Container\"} },\n"
                + "                     \"relationships\": { \"uses\": {\"notation\":\"uses\"} } },\n"
                + "  \"model\": {\n"
                + "    \"backend\": { \"kind\":\"system\", \"title\":\"Backend\", \"children\": {\n"
                + "      \"api\": { \"kind\":\"container\", \"title\":\"API\", \"codeMapping\": {\"packages\":[\"com.acme.backend.api\"]} },\n"
                + "      \"svc\": { \"kind\":\"container\", \"title\":\"Service\", \"codeMapping\": {\"packages\":[\"com.acme.backend.svc\"]} },\n"
                + "      \"db\":  { \"kind\":\"container\", \"title\":\"Data\", \"codeMapping\": {\"packages\":[\"com.acme.backend.db\"]} }\n"
                + "    }}\n"
                + "  },\n"
                + "  \"relationships\": [\n"
                + "    { \"from\":\"backend.api\", \"to\":\"backend.svc\", \"kind\":\"uses\" },\n"
                + "    { \"from\":\"backend.svc\", \"to\":\"backend.db\", \"kind\":\"uses\" }\n"
                + "  ],\n"
                + "  \"views\": { \"layers\": { \"title\":\"Schichten\", \"scope\":\"backend\", \"include\":[\"backend.*\"] } },\n"
                + "  \"toBe\": { \"elements\": {}, \"relationships\": [] }\n"
                + "}\n";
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
        String jsonc =
                "{ \"model\": {\n"
                + "    \"backend.api\": { \"kind\":\"container\", \"title\":\"API\", \"codeMapping\": {\"packages\":[\"com.acme.backend.api\"]} }\n"
                + "} }\n";
        BausteinsichtModel model = ModelLoader.load(new ByteArrayInputStream(jsonc.getBytes(StandardCharsets.UTF_8)));

        Map<String, Element> flat = model.flatModel();
        assertThat(flat).containsOnlyKeys("backend.api");
        assertThat(flat.get("backend.api").packages()).containsExactly("com.acme.backend.api");
    }

    @Test
    void rejectsDuplicateCanonicalId() {
        // A flat "backend.api" key and a nested "backend" with child "api" both resolve
        // to the id "backend.api". One would silently replace the other and its
        // codeMapping would stop being enforced, so flattening must fail loudly.
        String jsonc =
                "{ \"model\": {\n"
                + "    \"backend.api\": { \"kind\":\"container\", \"title\":\"API\", \"codeMapping\": {\"packages\":[\"com.acme.backend.api\"]} },\n"
                + "    \"backend\": { \"kind\":\"system\", \"title\":\"Backend\", \"children\": {\n"
                + "      \"api\": { \"kind\":\"container\", \"title\":\"API (nested)\", \"codeMapping\": {\"packages\":[\"com.acme.other\"]} }\n"
                + "    }}\n"
                + "} }\n";
        BausteinsichtModel model = ModelLoader.load(new ByteArrayInputStream(jsonc.getBytes(StandardCharsets.UTF_8)));

        assertThatThrownBy(model::flatModel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("duplicate element id 'backend.api'");
    }
}
