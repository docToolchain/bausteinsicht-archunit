package org.doctoolchain.bausteinsicht.archunit.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A model element. The adapter reads {@code codeMapping} (for the forward rules) and
 * {@code children} (to flatten a real, nested Bausteinsicht model to dotted ids). Other
 * Bausteinsicht fields are kept for readability but not required by the adapter.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Element {

    private String kind;
    private String title;
    private CodeMapping codeMapping;
    private Map<String, Element> children;

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public CodeMapping getCodeMapping() {
        return codeMapping;
    }

    public void setCodeMapping(CodeMapping codeMapping) {
        this.codeMapping = codeMapping;
    }

    public Map<String, Element> getChildren() {
        return children;
    }

    public void setChildren(Map<String, Element> children) {
        this.children = children;
    }

    /** The mapped packages of this element, or an empty list if none are declared. */
    public List<String> packages() {
        if (codeMapping == null || codeMapping.getPackages() == null) {
            return Collections.emptyList();
        }
        return codeMapping.getPackages();
    }
}
