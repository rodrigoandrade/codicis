package br.com.codicis.application.command;

import java.util.Objects;

/**
 * Represents the input data required to execute a source code analysis.
 *
 * <p>This command carries the project identification, source file name,
 * and source code to be analyzed.</p>
 *
 * @param projectKey the identifier of the project being analyzed
 * @param sourceName the name of the source file
 * @param sourceCode the source code content to be analyzed
 */
public record AnalyzeSourceCommand(
        String projectKey,
        String sourceName,
        String sourceCode
) {

    /**
     * Validates the command data during record construction.
     *
     * @throws NullPointerException if any required field is null
     * @throws IllegalArgumentException if any required field is blank
     */
    public AnalyzeSourceCommand {
        Objects.requireNonNull(projectKey, "Project key cannot be null");
        Objects.requireNonNull(sourceName, "Source name cannot be null");
        Objects.requireNonNull(sourceCode, "Source code cannot be null");

        if (projectKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Project key cannot be blank"
            );
        }

        if (sourceName.isBlank()) {
            throw new IllegalArgumentException(
                    "Source name cannot be blank"
            );
        }

        if (sourceCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Source code cannot be blank"
            );
        }
    }

}

