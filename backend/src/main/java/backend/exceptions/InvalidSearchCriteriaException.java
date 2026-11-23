package backend.exceptions;

/** Wrong search parameters. HTTP 400. */
public class InvalidSearchCriteriaException extends AimsException {

    public InvalidSearchCriteriaException(String message) {
        super("VALIDATION_ERROR", message);
    }
}
