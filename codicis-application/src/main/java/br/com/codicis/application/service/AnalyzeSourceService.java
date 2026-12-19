package br.com.codicis.application.service;

import br.com.codicis.application.command.AnalyzeSourceCommand;
import br.com.codicis.application.port.in.AnalyzeSourceUseCase;
import br.com.codicis.application.port.out.SourceAnalyzerPort;
import br.com.codicis.domain.model.Analysis;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Implements the source code analysis use case.
 *
 * <p>This service coordinates the analysis workflow by creating an
 * analysis instance and delegating the actual source inspection
 * to the {@link SourceAnalyzerPort}.</p>
 *
 * <p>The service does not depend on any specific parsing technology
 * or framework.</p>
 */
public class AnalyzeSourceService implements AnalyzeSourceUseCase {

    private final SourceAnalyzerPort sourceAnalyzerPort;

    /**
     * Creates the analysis service with the required analyzer port.
     *
     * @param sourceAnalyzerPort the output port used to analyze source code
     * @throws NullPointerException if the analyzer port is null
     */
    public AnalyzeSourceService(
            SourceAnalyzerPort sourceAnalyzerPort
    ) {
        this.sourceAnalyzerPort = Objects.requireNonNull(
                sourceAnalyzerPort,
                "Source analyzer port cannot be null"
        );
    }

    /**
     * Executes the source code analysis workflow.
     *
     * <p>The method creates a new analysis in the running state
     * and delegates the source inspection to the configured analyzer.</p>
     *
     * @param command the input data required to execute the analysis
     * @return the analysis result returned by the analyzer
     * @throws NullPointerException if the command is null
     */
    @Override
    public Analysis execute(AnalyzeSourceCommand command) {

        Objects.requireNonNull(command, "Command cannot be null");

        Analysis analysis = Analysis.start(
                UUID.randomUUID(),
                command.projectKey(),
                command.sourceName(),
                Instant.now()
        );

        return sourceAnalyzerPort.analyze(
                analysis,
                command.sourceCode()
        );
    }

}
