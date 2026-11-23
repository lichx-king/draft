package backend.exceptions;

public class LimitExceededException extends AimsException {
    public LimitExceededException(String message) {
        super("LIMIT_EXCEEDED", message);
    }
}