package backend.exceptions;

public class SecurityLimitException extends AimsException {
    public SecurityLimitException(String message) {
        super("FORBIDDEN", message);
    }
}