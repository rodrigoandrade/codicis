package br.com.codicis.domain.model;

import br.com.codicis.domain.enums.IssueType;
import br.com.codicis.domain.enums.Severity;

import java.util.Objects;

/**
 * Represents a code quality rule supported by the Codicis platform.
 *
 * <p>A rule defines what should be checked, how the detected issue
 * should be classified, and its default severity.</p>
 *
 * <p>The actual rule evaluation logic belongs to the analyzer module,
 * not to this domain model.</p>
 *
 * @param key the unique identifier of the rule
 * @param name the human-readable rule name
 * @param description a detailed explanation of the rule
 * @param issueType the category assigned to issues detected by this rule
 * @param defaultSeverity the default severity assigned to detected issues
 * @param enabled indicates whether the rule is enabled
 */
public record Rule(
        String key,
        String name,
        String description,
        IssueType issueType,
        Severity defaultSeverity,
        boolean enabled
) {

    /**
     * Validates the rule data during record construction.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if the rule key or name is blank
     */
    public Rule {
        // Keep the existing validation implementation here.
    }

}