package br.com.codicis.domain.enums;

/**
 * Defines the categories of issues that can be detected during code analysis.
 *
 * <p>Issue types allow the Codicis platform to classify findings
 * according to their nature and impact.</p>
 */
public enum IssueType {

    /** Represents a defect that may cause incorrect application behavior. */
    BUG,

    /** Represents a potential security vulnerability in the source code. */
    VULNERABILITY,

    /** Represents code that violates maintainability or readability best practices. */
    CODE_SMELL,

    /** Represents code that may negatively impact application performance. */
    PERFORMANCE

}