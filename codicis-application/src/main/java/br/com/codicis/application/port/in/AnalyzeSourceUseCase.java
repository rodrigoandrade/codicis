package br.com.codicis.application.port.in;

import br.com.codicis.application.command.AnalyzeSourceCommand;
import br.com.codicis.domain.model.Analysis;

/**
 * Defines the input port for executing source code analysis.
 *
 * <p>This interface represents an application capability and allows
 * external adapters, such as REST controllers or command-line interfaces,
 * to trigger an analysis without depending on its implementation.</p>
 */
public interface AnalyzeSourceUseCase {

    /**
     * Executes a source code analysis using the supplied command.
     *
     * @param command the input data required to perform the analysis
     * @return the resulting analysis with its execution status and results
     * @throws NullPointerException if the command is null
     */
    Analysis execute(AnalyzeSourceCommand command);

}
