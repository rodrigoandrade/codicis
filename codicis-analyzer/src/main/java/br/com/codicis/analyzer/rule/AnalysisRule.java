package br.com.codicis.analyzer.rule;

import br.com.codicis.domain.model.AnalysisIssue;
import com.github.javaparser.ast.CompilationUnit;

import java.util.List;

/**
 * Defines the contract for a Java source code quality analysis rule.
 *
 * <p>Each implementation is responsible for inspecting a parsed Java
 * compilation unit and identifying potential code quality issues.</p>
 *
 * <p>Rules must be independent and should not modify the provided
 * compilation unit.</p>
 */
public interface AnalysisRule {

    /**
     * Returns the unique identifier of this rule.
     *
     * <p>Rule keys should follow a consistent naming convention,
     * for example: JAVA001 or JAVA_COMPLEXITY_001.</p>
     *
     * @return unique rule identifier
     */
    String getKey();

    /**
     * Returns the human-readable name of this rule.
     *
     * @return rule name
     */
    String getName();

    /**
     * Analyzes the provided Java compilation unit.
     *
     * @param compilationUnit parsed Java source code
     * @return list of issues detected by this rule;
     *         an empty list means no issues were found
     */
    List<AnalysisIssue> analyze(CompilationUnit compilationUnit);

}
