package backend.exceptions;

/*
 * SOLID (Lab 12):
 *   - LSP: Conforms. ApiExceptionHandler handles every subclass through the base type.
 */
/*
 * Coupling:
 *   - No dependency on other AIMS classes. Its code is read as a control flag by
 *     ApiExceptionHandler (control coupling, see that class).
 * Cohesion: Functional. Carries the code, message and details of one application error.
 */
/**
 * Base class of all application exceptions (Lab 06, 4.16.1).
 */
public abstract class AimsException extends RuntimeException {

    private final String code;
    /** Extra data for the screen, e.g. stock shortages or field errors; null when none. */
    private final Object details;

    protected AimsException(String code, String message) {
        this(code, message, null);
    }

    protected AimsException(String code, String message, Object details) {
        super(message);
        this.code = code;
        this.details = details;
    }

    public String getCode() {
        return code;
    }

    public Object getDetails() {
        return details;
    }
}
