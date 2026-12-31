package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: a limit is exceeded.
 */
public class LimitExceededException extends AimsException {
    public LimitExceededException(String message) {
        super("LIMIT_EXCEEDED", message);
    }
}