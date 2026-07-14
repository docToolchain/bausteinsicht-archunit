package org.doctoolchain.bausteinsicht.archunit.codegraph;

import java.util.ArrayList;
import java.util.List;

/**
 * The reverse contract: a minimal, language-neutral package dependency graph that a
 * code-side extractor emits and Bausteinsicht ingests as an {@code asIs} snapshot.
 */
public class CodeGraph {

    private String schemaVersion = "1.0";
    private String kind = "bausteinsicht.codegraph";
    private String language = "java";
    private String generatedBy = "bausteinsicht-archunit prototype";
    private List<CodeGraphNode> nodes = new ArrayList<>();
    private List<CodeGraphEdge> edges = new ArrayList<>();

    public String getSchemaVersion() {
        return schemaVersion;
    }

    public void setSchemaVersion(String schemaVersion) {
        this.schemaVersion = schemaVersion;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public List<CodeGraphNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<CodeGraphNode> nodes) {
        this.nodes = nodes;
    }

    public List<CodeGraphEdge> getEdges() {
        return edges;
    }

    public void setEdges(List<CodeGraphEdge> edges) {
        this.edges = edges;
    }
}
