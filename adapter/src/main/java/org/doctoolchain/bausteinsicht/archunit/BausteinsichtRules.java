package org.doctoolchain.bausteinsicht.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;

import org.doctoolchain.bausteinsicht.archunit.model.BausteinsichtModel;
import org.doctoolchain.bausteinsicht.archunit.model.Element;
import org.doctoolchain.bausteinsicht.archunit.model.Relationship;

/**
 * Forward direction: builds ArchUnit rules directly from a Bausteinsicht model.
 *
 * <p>For every element that carries a {@code codeMapping}, its classes may only depend on
 * classes in its own packages, in the packages of elements it has an outgoing relationship
 * to, and in the JDK. This turns the modelled architecture into an enforceable code rule
 * without any intermediate diagram.
 */
public final class BausteinsichtRules {

    /** Always-allowed baseline packages (JDK). */
    private static final String[] BASELINE_ALLOWED = {"java..", "javax.."};

    private BausteinsichtRules() {
    }

    /**
     * Builds one ArchUnit rule per mapped element.
     *
     * @param model the Bausteinsicht model (forward contract)
     * @return the per-element rules
     */
    public static List<ArchRule> fromModel(BausteinsichtModel model) {
        List<ArchRule> rules = new ArrayList<>();

        // Flatten the (possibly nested) model to dotted ids so relationships, which
        // reference elements by their dotted id, resolve against the same keys.
        Map<String, Element> flat = model.flatModel();
        for (Map.Entry<String, Element> entry : flat.entrySet()) {
            String elementId = entry.getKey();
            List<String> ownPackages = entry.getValue().packages();
            if (ownPackages.isEmpty()) {
                continue;
            }

            Set<String> allowed = new LinkedHashSet<>(ownPackages);
            for (Relationship relationship : model.getRelationships()) {
                if (elementId.equals(relationship.getFrom())) {
                    Element target = flat.get(relationship.getTo());
                    if (target != null) {
                        allowed.addAll(target.packages());
                    }
                }
            }

            rules.add(classes()
                    .that().resideInAnyPackage(matchers(ownPackages))
                    .should().onlyDependOnClassesThat().resideInAnyPackage(allowedMatchers(allowed))
                    .as("element '" + elementId + "' may only depend on its allowed packages")
                    .allowEmptyShould(true));
        }

        if (rules.isEmpty()) {
            throw new IllegalArgumentException("model contains no element with a codeMapping");
        }
        return rules;
    }

    /**
     * Builds the rules from the model and checks them against the imported classes.
     * Throws an {@link AssertionError} (ArchUnit's failure) on the first violated rule.
     *
     * @param model   the Bausteinsicht model
     * @param classes the imported production classes
     */
    public static void check(BausteinsichtModel model, JavaClasses classes) {
        for (ArchRule rule : fromModel(model)) {
            rule.check(classes);
        }
    }

    /**
     * Loads a Bausteinsicht model from the given JSONC file and checks the imported classes
     * against it — the entry point a consuming project's ArchUnit test uses.
     *
     * @param modelFile the Bausteinsicht JSONC model file
     * @param classes   the imported production classes
     */
    public static void check(Path modelFile, JavaClasses classes) {
        check(ModelLoader.load(modelFile), classes);
    }

    private static String[] matchers(List<String> packages) {
        return packages.stream().map(p -> p + "..").toArray(String[]::new);
    }

    private static String[] allowedMatchers(Set<String> packages) {
        List<String> all = new ArrayList<>();
        for (String p : packages) {
            all.add(p + "..");
        }
        for (String baseline : BASELINE_ALLOWED) {
            all.add(baseline);
        }
        return all.toArray(new String[0]);
    }
}
