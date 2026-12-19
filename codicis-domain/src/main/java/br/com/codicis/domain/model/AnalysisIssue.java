package br.com.codicis.domain.model;

import br.com.codicis.domain.enums.IssueType;
import br.com.codicis.domain.enums.Severity;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a code quality issue identified during a source code analysis.
 *
 * <p>An issue contains information about the violated rule, its location
 * in the source file, its category, and its severity.</p>
 *
 * @param id the unique identifier of the issue
 * @param ruleKey the unique key of the rule that detected the issue
 * @param message the description of the detected issue
 * @param filePath the path of the source file containing the issue
 * @param startLine the first source line affected by the issue
 * @param endLine the last source line affected by the issue
 * @param issueType the category assigned to the issue
 * @param severity the severity level assigned to the issue
 */
public record AnalysisIssue(
        UUID id,
        String ruleKey,
        String message,
        String filePath,
        int startLine,
        int endLine,
        IssueType issueType,
        Severity severity
) {

    /**
     * Validates the issue data during record construction.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if the rule key, message, or line range is invalid
     */
    public AnalysisIssue {
        // Keep the existing validation implementation here.
    }

}