package org.doctoolchain.bausteinsicht.archunit.model;

import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Maps a model element to the code it represents. For v1 this is a list of Java packages
 * (base package names, e.g. {@code com.acme.backend.api}); subpackages are implied.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CodeMapping {

    private List<String> packages = Collections.emptyList();

    public List<String> getPackages() {
        return packages;
    }

    public void setPackages(List<String> packages) {
        this.packages = packages;
    }
}
