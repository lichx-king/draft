package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: a security limit is reached.
 */
public class SecurityLimitException extends AimsException {
    public SecurityLimitException(String message) {
        super("FORBIDDEN", message);
    }
}