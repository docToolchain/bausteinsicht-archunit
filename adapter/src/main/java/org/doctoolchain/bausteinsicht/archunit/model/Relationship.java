package org.doctoolchain.bausteinsicht.archunit.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A directed relationship between two elements, referenced by their model ids. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Relationship {

    private String from;
    private String to;
    private String kind;

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }
}
