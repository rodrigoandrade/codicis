package br.com.codicis.application.port.out;

import br.com.codicis.domain.model.Analysis;

/**
 * Defines the output port responsible for analyzing source code.
 *
 * <p>This interface isolates the application layer from concrete
 * source analysis implementations, such as JavaParser-based analyzers.</p>
 *
 * <p>Implementations are expected to evaluate the supplied source code
 * and return the resulting analysis.</p>
 */
public interface SourceAnalyzerPort {

    /**
     * Analyzes the supplied source code and produces an analysis result.
     *
     * @param analysis the analysis currently being executed
     * @param sourceCode the source code content to inspect
     * @return the analysis containing the detected issues and calculated metrics
     */
    Analysis analyze(Analysis analysis, String sourceCode);

}
