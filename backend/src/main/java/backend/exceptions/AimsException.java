package backend.exceptions;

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
