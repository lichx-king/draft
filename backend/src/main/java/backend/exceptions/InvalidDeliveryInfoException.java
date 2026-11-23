package backend.exceptions;

import java.util.Map;

/** details maps each wrong field of the delivery form to its message. */
public class InvalidDeliveryInfoException extends AimsException {

    public InvalidDeliveryInfoException(Map<String, String> fieldErrors) {
        super("VALIDATION_ERROR", "Please correct the delivery information.", fieldErrors);
    }
}
