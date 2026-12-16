package org.doctoolchain.bausteinsicht.archunit.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A view of a real Bausteinsicht model — the parts the adapter needs: the element tree
 * and the relationships. The model may be nested (elements carry {@code children}); the
 * adapter flattens it to dotted ids (e.g. {@code backend.api}) via {@link #flatModel()}.
 * A flat model (top-level keys already carrying dots) works unchanged. Unknown sections
 * (specification, views, asIs, toBe, constraints, …) are ignored, so a real Bausteinsicht
 * JSONC file parses without change.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BausteinsichtModel {

    private Map<String, Element> model = new LinkedHashMap<>();
    private List<Relationship> relationships = Collections.emptyList();

    public Map<String, Element> getModel() {
        return model;
    }

    public void setModel(Map<String, Element> model) {
        this.model = model;
    }

    public List<Relationship> getRelationships() {
        return relationships;
    }

    public void setRelationships(List<Relationship> relationships) {
        this.relationships = relationships;
    }

    /**
     * Flattens the (possibly nested) element tree to a map keyed by dotted id. A nested
     * element {@code backend} with child {@code api} becomes {@code backend.api}; a flat
     * top-level key such as {@code backend.api} is kept as-is. Every element — containers
     * and leaves alike — appears in the result, preserving document order.
     *
     * @return the flat element map keyed by dotted id
     */
    public Map<String, Element> flatModel() {
        Map<String, Element> flat = new LinkedHashMap<>();
        flatten("", model, flat);
        return flat;
    }

    private static void flatten(String prefix, Map<String, Element> level, Map<String, Element> out) {
        if (level == null) {
            return;
        }
        for (Map.Entry<String, Element> entry : level.entrySet()) {
            String id = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Element element = entry.getValue();
            if (out.containsKey(id)) {
                throw new IllegalStateException(
                        "duplicate element id '" + id + "' in the Bausteinsicht model: a flat key and a "
                                + "nested element both resolve to it. One would silently replace the other, "
                                + "so the architecture check would stop enforcing its codeMapping. "
                                + "Rename one of them.");
            }
            out.put(id, element);
            if (element != null) {
                flatten(id, element.getChildren(), out);
            }
        }
    }
}
