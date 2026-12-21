package br.com.codicis.analyzer.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.Problem;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Parses Java source code into an Abstract Syntax Tree (AST).
 *
 * <p>This class encapsulates the JavaParser configuration and provides
 * a centralized entry point for parsing Java source code within Codicis.</p>
 *
 * <p>Parsing errors are reported through {@link JavaSourceParserException},
 * allowing the application to handle invalid source code consistently.</p>
 */
public final class JavaSourceParser {

    private final JavaParser javaParser;

    /**
     * Creates a Java source parser using the default parser configuration.
     */
    public JavaSourceParser() {
        ParserConfiguration configuration = new ParserConfiguration();

        this.javaParser = new JavaParser(configuration);
    }

    /**
     * Parses the provided Java source code into a compilation unit.
     *
     * @param sourceCode Java source code to be parsed
     * @return the parsed compilation unit
     * @throws IllegalArgumentException if the source code is null or blank
     * @throws JavaSourceParserException if the source code contains syntax errors
     */
    public CompilationUnit parse(String sourceCode) {

        if (sourceCode == null || sourceCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source code must not be null or blank."
            );
        }

        ParseResult<CompilationUnit> parseResult =
                javaParser.parse(sourceCode);

        if (!parseResult.isSuccessful() || parseResult.getResult().isEmpty()) {
            throw new JavaSourceParserException(
                    buildErrorMessage(parseResult.getProblems())
            );
        }

        return parseResult.getResult().orElseThrow();
    }

    /**
     * Builds a readable error message from JavaParser problems.
     *
     * @param problems parsing problems reported by JavaParser
     * @return a formatted error message
     */
    private String buildErrorMessage(List<Problem> problems) {

        if (problems == null || problems.isEmpty()) {
            return "Unable to parse Java source code.";
        }

        String details = problems.stream()
                .map(Problem::getMessage)
                .collect(Collectors.joining("; "));

        return "Java source parsing failed: " + details;
    }
}
