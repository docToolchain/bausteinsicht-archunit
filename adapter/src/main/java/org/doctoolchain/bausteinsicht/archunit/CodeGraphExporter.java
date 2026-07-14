package org.doctoolchain.bausteinsicht.archunit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;

import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraph;
import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraphEdge;
import org.doctoolchain.bausteinsicht.archunit.codegraph.CodeGraphNode;

/**
 * Reverse direction: extracts the real package dependency graph from imported classes and
 * emits it as the {@link CodeGraph} reverse contract. Bausteinsicht ingests this as an
 * {@code asIs} snapshot and diffs it against the model.
 */
public final class CodeGraphExporter {

    private static final int MAX_EXAMPLES_PER_EDGE = 3;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private CodeGraphExporter() {
    }

    /**
     * Builds a package-level dependency graph, keeping only packages within {@code basePackage}.
     *
     * @param classes     the imported production classes
     * @param basePackage the base package to restrict the graph to (e.g. {@code com.acme})
     * @return the code graph (nodes and edges sorted for determinism)
     */
    public static CodeGraph export(JavaClasses classes, String basePackage) {
        TreeSet<String> packages = new TreeSet<>();
        // from -> (to -> aggregation)
        TreeMap<String, TreeMap<String, EdgeAggregation>> edges = new TreeMap<>();

        for (JavaClass javaClass : classes) {
            String fromPackage = javaClass.getPackageName();
            if (!within(fromPackage, basePackage)) {
                continue;
            }
            packages.add(fromPackage);

            for (Dependency dependency : javaClass.getDirectDependenciesFromSelf()) {
                String toPackage = dependency.getTargetClass().getPackageName();
                if (!within(toPackage, basePackage) || fromPackage.equals(toPackage)) {
                    continue;
                }
                packages.add(toPackage);
                EdgeAggregation aggregation = edges
                        .computeIfAbsent(fromPackage, k -> new TreeMap<>())
                        .computeIfAbsent(toPackage, k -> new EdgeAggregation());
                aggregation.weight++;
                if (aggregation.examples.size() < MAX_EXAMPLES_PER_EDGE) {
                    aggregation.examples.add(dependency.getOriginClass().getSimpleName()
                            + " -> " + dependency.getTargetClass().getSimpleName());
                }
            }
        }

        CodeGraph graph = new CodeGraph();
        List<CodeGraphNode> nodes = new ArrayList<>();
        for (String pkg : packages) {
            nodes.add(new CodeGraphNode(pkg));
        }
        graph.setNodes(nodes);

        List<CodeGraphEdge> edgeList = new ArrayList<>();
        for (Map.Entry<String, TreeMap<String, EdgeAggregation>> from : edges.entrySet()) {
            for (Map.Entry<String, EdgeAggregation> to : from.getValue().entrySet()) {
                CodeGraphEdge edge = new CodeGraphEdge(from.getKey(), to.getKey());
                edge.setWeight(to.getValue().weight);
                edge.setExamples(to.getValue().examples);
                edgeList.add(edge);
            }
        }
        graph.setEdges(edgeList);
        return graph;
    }

    /** Writes the graph as pretty-printed JSON. */
    public static void writeJson(CodeGraph graph, Path target) {
        try {
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(Files.newOutputStream(target), graph);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write code graph: " + target, e);
        }
    }

    private static boolean within(String pkg, String basePackage) {
        return pkg.equals(basePackage) || pkg.startsWith(basePackage + ".");
    }

    private static final class EdgeAggregation {
        private int weight;
        private final List<String> examples = new ArrayList<>();
    }
}
