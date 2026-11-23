package backend.exceptions;

public class InvalidProductDataException extends AimsException {
    public InvalidProductDataException(String message) {
        super("VALIDATION_ERROR", message);
    }
}