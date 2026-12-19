package br.com.codicis.application.exception;

/**
 * Indicates that a source code analysis request contains invalid data.
 *
 * <p>This exception represents an application-level validation error
 * and can be translated into an appropriate response by the API layer.</p>
 */
public class InvalidAnalysisRequestException
        extends RuntimeException {

    public InvalidAnalysisRequestException(String message) {
        super(message);
    }

}
