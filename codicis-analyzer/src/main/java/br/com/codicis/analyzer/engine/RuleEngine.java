package br.com.codicis.analyzer.engine;

import br.com.codicis.analyzer.rule.AnalysisRule;
import br.com.codicis.domain.model.AnalysisIssue;
import com.github.javaparser.ast.CompilationUnit;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Executes registered analysis rules against a Java compilation unit.
 *
 * <p>The rule engine centralizes rule execution and consolidates
 * all issues reported by the registered analysis rules.</p>
 *
 * <p>Rules are executed in the order in which they are registered.
 * Each rule is responsible for inspecting the compilation unit
 * and returning its detected issues.</p>
 */
public final class RuleEngine {

    private final List<AnalysisRule> rules;

    /**
     * Creates a rule engine with the specified analysis rules.
     *
     * @param rules analysis rules to be executed
     * @throws NullPointerException if the rules collection is null
     * @throws IllegalArgumentException if the collection contains null rules
     */
    public RuleEngine(List<AnalysisRule> rules) {
        Objects.requireNonNull(rules, "Rules collection must not be null.");

        if (rules.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "Rules collection must not contain null elements."
            );
        }

        this.rules = List.copyOf(rules);
    }

    /**
     * Executes all registered rules against the provided compilation unit.
     *
     * @param compilationUnit parsed Java source code
     * @return immutable list containing all detected issues
     * @throws NullPointerException if the compilation unit is null
     * @throws IllegalStateException if a rule returns null instead of an issue list
     */
    public List<AnalysisIssue> execute(CompilationUnit compilationUnit) {

        Objects.requireNonNull(
                compilationUnit,
                "Compilation unit must not be null."
        );

        List<AnalysisIssue> issues = new ArrayList<>();

        for (AnalysisRule rule : rules) {
            List<AnalysisIssue> ruleIssues = Objects.requireNonNull(
                    rule.analyze(compilationUnit),
                    "Rule '%s' returned a null issue list."
                            .formatted(rule.getKey())
            );

            issues.addAll(ruleIssues);
        }

        return List.copyOf(issues);
    }

    /**
     * Returns the number of registered analysis rules.
     *
     * @return number of registered rules
     */
    public int getRuleCount() {
        return rules.size();
    }

}
