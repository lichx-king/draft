package backend.exceptions;

import java.util.Map;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 *   - The field errors map is passed as untyped details (stamp coupling) instead of
 *     ErrorResponse.fieldErrors.
 * Cohesion: Functional. Reports one error: the delivery form is invalid.
 */
/** details maps each wrong field of the delivery form to its message. */
public class InvalidDeliveryInfoException extends AimsException {

    public InvalidDeliveryInfoException(Map<String, String> fieldErrors) {
        super("VALIDATION_ERROR", "Please correct the delivery information.", fieldErrors);
    }
}
