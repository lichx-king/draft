package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: invalid search criteria.
 */
/** Wrong search parameters. HTTP 400. */
public class InvalidSearchCriteriaException extends AimsException {

    public InvalidSearchCriteriaException(String message) {
        super("VALIDATION_ERROR", message);
    }
}
