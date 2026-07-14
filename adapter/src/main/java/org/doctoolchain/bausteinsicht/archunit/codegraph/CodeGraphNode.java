package org.doctoolchain.bausteinsicht.archunit.codegraph;

/** A node in the {@link CodeGraph}: one package. */
public class CodeGraphNode {

    private String id;
    private String kind = "package";

    public CodeGraphNode() {
    }

    public CodeGraphNode(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }
}
