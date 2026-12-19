package br.com.codicis.domain.model;

import br.com.codicis.domain.enums.AnalysisStatus;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a source code analysis aggregate.
 *
 * <p>An analysis tracks the execution lifecycle of a code inspection,
 * including its identity, project information, execution timestamps,
 * detected issues, and calculated metrics.</p>
 *
 * <p>The class is immutable. State transitions produce new instances
 * instead of modifying the existing analysis.</p>
 */
public final class Analysis {

    private final UUID id;
    private final String projectKey;
    private final String sourceName;
    private final AnalysisStatus status;
    private final Instant startedAt;
    private final Instant finishedAt;
    private final List<AnalysisIssue> issues;
    private final List<CodeMetric> metrics;

    /**
     * Creates an analysis instance with the specified state.
     *
     * @param id the unique analysis identifier
     * @param projectKey the identifier of the analyzed project
     * @param sourceName the name of the analyzed source file
     * @param status the current analysis status
     * @param startedAt the analysis start timestamp
     * @param finishedAt the analysis completion timestamp, or null if unfinished
     * @param issues the issues detected during analysis
     * @param metrics the metrics calculated during analysis
     */
    private Analysis(
            UUID id,
            String projectKey,
            String sourceName,
            AnalysisStatus status,
            Instant startedAt,
            Instant finishedAt,
            List<AnalysisIssue> issues,
            List<CodeMetric> metrics
    ) {
        this.id = Objects.requireNonNull(id);
        this.projectKey = Objects.requireNonNull(projectKey);
        this.sourceName = Objects.requireNonNull(sourceName);
        this.status = Objects.requireNonNull(status);
        this.startedAt = Objects.requireNonNull(startedAt);
        this.finishedAt = finishedAt;
        this.issues = List.copyOf(issues);
        this.metrics = List.copyOf(metrics);

        if (projectKey.isBlank() || sourceName.isBlank()) {
            throw new IllegalArgumentException(
                    "Project key and source name cannot be blank"
            );
        }
    }

    /**
     * Creates and starts a new source code analysis.
     *
     * @param id the unique analysis identifier
     * @param projectKey the identifier of the project being analyzed
     * @param sourceName the name of the source file being analyzed
     * @param startedAt the timestamp when the analysis starts
     * @return a new analysis in the {@link AnalysisStatus#RUNNING} state
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the project key or source name is blank
     */
    public static Analysis start(
            UUID id,
            String projectKey,
            String sourceName,
            Instant startedAt
    ) {
        return new Analysis(
                id,
                projectKey,
                sourceName,
                AnalysisStatus.RUNNING,
                startedAt,
                null,
                List.of(),
                List.of()
        );
    }

    /**
     * Completes a running analysis with its detected issues and calculated metrics.
     *
     * <p>The current instance remains unchanged. A new completed instance
     * is returned with the supplied results.</p>
     *
     * @param issues the issues detected during the analysis
     * @param metrics the metrics calculated during the analysis
     * @param finishedAt the timestamp when the analysis finishes
     * @return a new analysis in the {@link AnalysisStatus#COMPLETED} state
     * @throws IllegalStateException if the analysis is not running
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if the finish timestamp precedes the start timestamp
     */
    public Analysis complete(
            List<AnalysisIssue> issues,
            List<CodeMetric> metrics,
            Instant finishedAt
    ) {
        if (status != AnalysisStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only running analyses can be completed"
            );
        }

        Objects.requireNonNull(issues);
        Objects.requireNonNull(metrics);
        Objects.requireNonNull(finishedAt);

        if (finishedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException(
                    "Finished time cannot be before started time"
            );
        }

        return new Analysis(
                id,
                projectKey,
                sourceName,
                AnalysisStatus.COMPLETED,
                startedAt,
                finishedAt,
                issues,
                metrics
        );
    }

    /**
     * Marks a running analysis as failed.
     *
     * <p>The current instance remains unchanged. A new failed instance
     * is returned without issues or metrics.</p>
     *
     * @param finishedAt the timestamp when the analysis failed
     * @return a new analysis in the {@link AnalysisStatus#FAILED} state
     * @throws IllegalStateException if the analysis is not running
     * @throws NullPointerException if the finish timestamp is null
     * @throws IllegalArgumentException if the finish timestamp precedes the start timestamp
     */
    public Analysis fail(Instant finishedAt) {
        if (status != AnalysisStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only running analyses can fail"
            );
        }

        Objects.requireNonNull(finishedAt);

        if (finishedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException(
                    "Finished time cannot be before started time"
            );
        }

        return new Analysis(
                id,
                projectKey,
                sourceName,
                AnalysisStatus.FAILED,
                startedAt,
                finishedAt,
                List.of(),
                List.of()
        );
    }

    /**
     * Returns the unique identifier of this analysis.
     *
     * @return the analysis identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the identifier of the analyzed project.
     *
     * @return the project key
     */
    public String getProjectKey() {
        return projectKey;
    }

    /**
     * Returns the name of the analyzed source file.
     *
     * @return the source file name
     */
    public String getSourceName() {
        return sourceName;
    }

    /**
     * Returns the current lifecycle status of this analysis.
     *
     * @return the analysis status
     */
    public AnalysisStatus getStatus() {
        return status;
    }

    /**
     * Returns the timestamp when the analysis started.
     *
     * @return the analysis start timestamp
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Returns the timestamp when the analysis finished.
     *
     * @return the finish timestamp, or null if the analysis has not finished
     */
    public Instant getFinishedAt() {
        return finishedAt;
    }

    /**
     * Returns the issues detected during the analysis.
     *
     * @return an unmodifiable list of analysis issues
     */
    public List<AnalysisIssue> getIssues() {
        return issues;
    }

    /**
     * Returns the metrics calculated during the analysis.
     *
     * @return an unmodifiable list of code metrics
     */
    public List<CodeMetric> getMetrics() {
        return metrics;
    }

}