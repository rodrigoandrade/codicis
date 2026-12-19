package br.com.codicis.domain.enums;

/**
 * Defines the severity levels assigned to code quality issues.
 *
 * <p>Each severity level has a numeric priority that can be used
 * to compare the relative importance of issues.</p>
 */
public enum Severity {

    /** Represents a critical issue that requires immediate attention. */
    BLOCKER(5),

    /** Represents a high-impact issue that should be addressed promptly. */
    CRITICAL(4),

    /** Represents a significant issue that should be fixed. */
    MAJOR(3),

    /** Represents a minor issue with limited impact. */
    MINOR(2),

    /** Represents informational feedback that does not necessarily require action. */
    INFO(1);

    private final int priority;

    Severity(int priority) {
        this.priority = priority;
    }

    /**
     * Returns the numeric priority associated with this severity.
     *
     * @return the severity priority, where higher values indicate greater severity
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Determines whether this severity has a higher priority than another severity.
     *
     * @param other the severity to compare against
     * @return {@code true} if this severity has a higher priority; {@code false} otherwise
     */
    public boolean isHigherThan(Severity other) {
        return this.priority > other.priority;
    }

}