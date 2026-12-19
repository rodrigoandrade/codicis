package br.com.codicis.domain.enums;

/**
 * Represents the lifecycle status of a source code analysis.
 *
 * <p>An analysis starts in the {@link #RUNNING} state and transitions
 * to either {@link #COMPLETED} or {@link #FAILED}.</p>
 */
public enum AnalysisStatus {

    /** Indicates that the analysis has been created but not started. */
    CREATED,

    /** Indicates that the analysis is currently being executed. */
    RUNNING,

    /** Indicates that the analysis has completed successfully. */
    COMPLETED,

    /** Indicates that the analysis execution has failed. */
    FAILED

}