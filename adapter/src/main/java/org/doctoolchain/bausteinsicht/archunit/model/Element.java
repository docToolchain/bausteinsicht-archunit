package org.doctoolchain.bausteinsicht.archunit.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A model element. The prototype only reads {@code codeMapping}; other Bausteinsicht
 * fields (kind, title, technology, tags, …) are ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Element {

    private CodeMapping codeMapping;

    public CodeMapping getCodeMapping() {
        return codeMapping;
    }

    public void setCodeMapping(CodeMapping codeMapping) {
        this.codeMapping = codeMapping;
    }

    /** The mapped packages of this element, or an empty list if none are declared. */
    public List<String> packages() {
        if (codeMapping == null || codeMapping.getPackages() == null) {
            return List.of();
        }
        return codeMapping.getPackages();
    }
}
