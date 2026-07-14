package org.doctoolchain.bausteinsicht.archunit.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Minimal view of a Bausteinsicht model — only the parts the Variant C prototype needs:
 * the flat element map and the relationships. Unknown fields (specification, views, …)
 * are ignored so a real Bausteinsicht JSONC file parses without change.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BausteinsichtModel {

    private Map<String, Element> model = new LinkedHashMap<>();
    private List<Relationship> relationships = List.of();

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
}
