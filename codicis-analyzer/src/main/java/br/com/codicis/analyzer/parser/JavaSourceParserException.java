package br.com.codicis.analyzer.parser;

/**
 * Exception thrown when Java source code cannot be parsed successfully.
 *
 * <p>This exception encapsulates parsing failures reported by JavaParser,
 * providing a consistent error type for the Codicis analyzer module.</p>
 */
public class JavaSourceParserException extends RuntimeException {

    /**
     * Creates a new parser exception with the specified error message.
     *
     * @param message description of the parsing failure
     */
    public JavaSourceParserException(String message) {
        super(message);
    }

    /**
     * Creates a new parser exception with the specified message and cause.
     *
     * @param message description of the parsing failure
     * @param cause original exception that caused the parsing failure
     */
    public JavaSourceParserException(String message, Throwable cause) {
        super(message, cause);
    }

}
