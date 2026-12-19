
package br.com.codicis.application.service;

import br.com.codicis.application.command.AnalyzeSourceCommand;
import br.com.codicis.application.port.out.SourceAnalyzerPort;
import br.com.codicis.domain.enums.AnalysisStatus;
import br.com.codicis.domain.model.Analysis;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AnalyzeSourceService}.
 *
 * <p>Verifies the source analysis workflow using a fake
 * implementation of {@link SourceAnalyzerPort}, without
 * requiring external infrastructure or parsing frameworks.</p>
 */
class AnalyzeSourceServiceTest {

    @Test
    void shouldExecuteSourceAnalysis() {

        SourceAnalyzerPort fakeAnalyzer = (analysis, sourceCode) ->
                analysis.complete(
                        List.of(),
                        List.of(),
                        analysis.getStartedAt().plusSeconds(10)
                );

        AnalyzeSourceService service =
                new AnalyzeSourceService(fakeAnalyzer);

        AnalyzeSourceCommand command = new AnalyzeSourceCommand(
                "customer-service",
                "CustomerService.java",
                """
                public class CustomerService {
                    public void execute() {
                        System.out.println("Hello");
                    }
                }
                """
        );

        Analysis result = service.execute(command);

        assertNotNull(result.getId());
        assertEquals("customer-service", result.getProjectKey());
        assertEquals("CustomerService.java", result.getSourceName());
        assertEquals(AnalysisStatus.COMPLETED, result.getStatus());
        assertNotNull(result.getFinishedAt());
    }

    @Test
    void shouldRejectNullAnalyzer() {

        assertThrows(
                NullPointerException.class,
                () -> new AnalyzeSourceService(null)
        );
    }

    @Test
    void shouldRejectNullCommand() {

        SourceAnalyzerPort fakeAnalyzer = (analysis, sourceCode) ->
                analysis;

        AnalyzeSourceService service =
                new AnalyzeSourceService(fakeAnalyzer);

        assertThrows(
                NullPointerException.class,
                () -> service.execute(null)
        );
    }

}
