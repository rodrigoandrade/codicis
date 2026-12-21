package br.com.codicis.analyzer;

import br.com.codicis.analyzer.parser.JavaSourceParser;
import br.com.codicis.application.port.out.SourceAnalyzerPort;
import br.com.codicis.domain.model.Analysis;

import java.util.List;
import java.util.Objects;

/**
 * Java source analyzer adapter that integrates the application layer
 * with the Java source parser.
 *
 * <p>This implementation is responsible for parsing Java source code
 * and preparing the analysis result for subsequent quality analysis
 * stages, such as rule execution and metric calculation.</p>
 */
public final class JavaParserSourceAnalyzer implements SourceAnalyzerPort {

    private final JavaSourceParser javaSourceParser;

    /**
     * Creates a Java parser source analyzer.
     *
     * @param javaSourceParser parser used to process Java source code
     * @throws NullPointerException if the parser is null
     */
    public JavaParserSourceAnalyzer(JavaSourceParser javaSourceParser) {
        this.javaSourceParser = Objects.requireNonNull(
                javaSourceParser,
                "Java source parser must not be null."
        );
    }

    /**
     * Parses the provided source code and returns the analysis result.
     *
     * @param analysis analysis currently being processed
     * @param sourceCode Java source code to analyze
     * @return the analysis result
     * @throws NullPointerException if the analysis is null
     * @throws IllegalArgumentException if the source code is null or blank
     * @throws br.com.codicis.analyzer.parser.JavaSourceParserException
     * if the source code contains syntax errors
     */
    @Override
    public Analysis analyze(Analysis analysis, String sourceCode) {

        Objects.requireNonNull(
                analysis,
                "Analysis must not be null."
        );

        javaSourceParser.parse(sourceCode);

        return analysis;
    }
}
