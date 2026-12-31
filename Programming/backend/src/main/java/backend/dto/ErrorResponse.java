package backend.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. The JSON body of an error answer. fieldErrors is never set: invalid fields are
 *   sent in details instead.
 */
/**
 * JSON body of every error answer (Lab 06, 4.12.31).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final String code;
    private final String message;
    private Map<String, String> fieldErrors;
    private Object details;

    public ErrorResponse(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
    public Object getDetails() { return details; }
    public void setDetails(Object details) { this.details = details; }
    public void setFieldErrors(Map<String, String> fieldErrors) { this.fieldErrors = fieldErrors; }
}
