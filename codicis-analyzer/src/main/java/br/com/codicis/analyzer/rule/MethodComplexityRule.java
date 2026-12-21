package br.com.codicis.analyzer.rule;

import br.com.codicis.analyzer.metrics.CyclomaticComplexityCalculator;
import br.com.codicis.domain.enums.IssueType;
import br.com.codicis.domain.enums.Severity;
import br.com.codicis.domain.model.AnalysisIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Detects Java methods with excessive cyclomatic complexity.
 *
 * <p>This rule analyzes each method in a compilation unit and
 * reports a code smell when its cyclomatic complexity exceeds
 * the configured maximum threshold.</p>
 *
 * <p>The complexity calculation is delegated to
 * {@link CyclomaticComplexityCalculator}.</p>
 */
public final class MethodComplexityRule implements AnalysisRule {

    private static final String RULE_KEY = "JAVA001";

    private static final String RULE_NAME =
            "Methods should not have excessive cyclomatic complexity";

    private static final String ISSUE_MESSAGE_TEMPLATE =
            "Method '%s' has cyclomatic complexity of %d. "
                    + "The maximum allowed complexity is %d.";

    private final CyclomaticComplexityCalculator calculator;
    private final int maximumComplexity;

    /**
     * Creates a method complexity rule.
     *
     * @param calculator calculator used to measure method complexity
     * @param maximumComplexity maximum allowed cyclomatic complexity
     * @throws NullPointerException if the calculator is null
     * @throws IllegalArgumentException if the maximum complexity is less than one
     */
    public MethodComplexityRule(
            CyclomaticComplexityCalculator calculator,
            int maximumComplexity
    ) {
        this.calculator = Objects.requireNonNull(
                calculator,
                "Cyclomatic complexity calculator must not be null."
        );

        if (maximumComplexity < 1) {
            throw new IllegalArgumentException(
                    "Maximum complexity must be greater than zero."
            );
        }

        this.maximumComplexity = maximumComplexity;
    }

    /**
     * Returns the unique key identifying this rule.
     *
     * @return rule key
     */
    @Override
    public String getKey() {
        return RULE_KEY;
    }

    /**
     * Returns the human-readable name of this rule.
     *
     * @return rule name
     */
    @Override
    public String getName() {
        return RULE_NAME;
    }

    /**
     * Analyzes all methods in the provided compilation unit.
     *
     * <p>Methods whose cyclomatic complexity exceeds the configured
     * maximum generate a code smell issue.</p>
     *
     * @param compilationUnit parsed Java source code
     * @return immutable list of detected issues
     * @throws NullPointerException if the compilation unit is null
     */
    @Override
    public List<AnalysisIssue> analyze(
            CompilationUnit compilationUnit
    ) {
        Objects.requireNonNull(
                compilationUnit,
                "Compilation unit must not be null."
        );

        return compilationUnit.findAll(MethodDeclaration.class)
                .stream()
                .map(this::analyzeMethod)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Analyzes an individual method.
     *
     * @param method method declaration to inspect
     * @return an issue when complexity exceeds the threshold,
     *         or null when the method complies with the rule
     */
    private AnalysisIssue analyzeMethod(MethodDeclaration method) {

        int complexity = calculator.calculate(method);

        if (complexity <= maximumComplexity) {
            return null;
        }

        int startLine = method.getBegin()
                .map(position -> position.line)
                .orElse(1);

        int endLine = method.getEnd()
                .map(position -> position.line)
                .orElse(startLine);

        return new AnalysisIssue(
                UUID.randomUUID(),
                RULE_KEY,
                ISSUE_MESSAGE_TEMPLATE.formatted(
                        method.getNameAsString(),
                        complexity,
                        maximumComplexity
                ),
                compilationUnitFilePath(method),
                startLine,
                endLine,
                IssueType.CODE_SMELL,
                Severity.MAJOR
        );
    }

    /**
     * Returns the source file path associated with a method.
     *
     * <p>When the compilation unit does not provide a storage path,
     * the method returns a fallback value.</p>
     *
     * @param method method declaration
     * @return source file path or fallback value
     */
    private String compilationUnitFilePath(MethodDeclaration method) {
        return method.findCompilationUnit()
                .flatMap(unit -> unit.getStorage())
                .map(storage -> storage.getPath().toString())
                .orElse("Unknown.java");
    }

}
