package org.doctoolchain.bausteinsicht.archunit.codegraph;

import java.util.ArrayList;
import java.util.List;

/** A directed edge in the {@link CodeGraph}: package {@code from} depends on package {@code to}. */
public class CodeGraphEdge {

    private String from;
    private String to;
    private int weight;
    private List<String> examples = new ArrayList<>();

    public CodeGraphEdge() {
    }

    public CodeGraphEdge(String from, String to) {
        this.from = from;
        this.to = to;
    }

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

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public List<String> getExamples() {
        return examples;
    }

    public void setExamples(List<String> examples) {
        this.examples = examples;
    }
}
