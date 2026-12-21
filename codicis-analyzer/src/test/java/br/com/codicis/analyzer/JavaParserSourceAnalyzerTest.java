package br.com.codicis.analyzer;

import br.com.codicis.analyzer.parser.JavaSourceParser;
import br.com.codicis.analyzer.parser.JavaSourceParserException;
import br.com.codicis.domain.model.Analysis;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JavaParserSourceAnalyzerTest {

    private JavaSourceParser javaSourceParser;
    private JavaParserSourceAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        javaSourceParser = new JavaSourceParser();
        analyzer = new JavaParserSourceAnalyzer(javaSourceParser);
    }

    @Test
    void shouldReturnAnalysisWhenSourceCodeIsValid() {
        Analysis analysis = Analysis.start(
                UUID.randomUUID(),
                "customer-service",
                "Customer.java",
                Instant.now()
        );

        String sourceCode = """
                public class Customer {
                    private String name;
                }
                """;

        Analysis result = analyzer.analyze(analysis, sourceCode);

        assertNotNull(result);
        assertSame(analysis, result);
    }

    @Test
    void shouldThrowExceptionWhenSourceCodeIsInvalid() {
        Analysis analysis = Analysis.start(
                UUID.randomUUID(),
                "customer-service",
                "Customer.java",
                Instant.now()
        );

        String sourceCode = """
                public class Customer {
                    public void createCustomer( {
                }
                """;

        assertThrows(
                JavaSourceParserException.class,
                () -> analyzer.analyze(analysis, sourceCode)
        );
    }

    @Test
    void shouldThrowExceptionWhenAnalysisIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> analyzer.analyze(null, "public class Customer {}")
        );
    }

    @Test
    void shouldThrowExceptionWhenParserIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new JavaParserSourceAnalyzer(null)
        );
    }
}
