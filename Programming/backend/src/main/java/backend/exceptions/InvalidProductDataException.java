package backend.exceptions;

import java.util.Map;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes an error code, a message and, when one field of the form is
 *     wrong, the message of that field as details (same format as InvalidDeliveryInfoException).
 * Cohesion: Functional. Reports one error: invalid product data.
 */
public class InvalidProductDataException extends AimsException {
    public InvalidProductDataException(String message) {
        super("VALIDATION_ERROR", message);
    }

    /** The error belongs to one field of the product form; the screen shows it under that field. */
    public InvalidProductDataException(String field, String message) {
        super("VALIDATION_ERROR", message, Map.of(field, message));
    }
}