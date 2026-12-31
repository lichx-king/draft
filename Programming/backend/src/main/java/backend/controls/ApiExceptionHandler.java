package backend.controls;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import backend.dto.ErrorResponse;
import backend.exceptions.AimsException;

/*
 * Design Decision (Declarative Lookup Map instead of Strategy / Command classes):
 *   - Rationale: Every AimsException renders the exact same ErrorResponse structure; only the HTTP
 *     status code varies by error code. Replacing the former switch and redundant handlers with an
 *     immutable Map<String, HttpStatus> removes branching and preserves error details uniformly without
 *     introducing over-engineered per-status Strategy or Command classes.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Translates AimsException instances into HTTP ErrorResponse bodies.
 *   - OCP: Improved. Status mappings live in a declarative registry (injectable for extension/testing)
 *     and redundant subclass handlers that previously dropped e.getDetails() are removed.
 *   - LSP: Conforms. Processes every AimsException subtype uniformly through the base contract.
 */
/*
 * Coupling:
 *   - AimsException: Data coupling. Reads code, message and details uniformly for all subclasses.
 *   - ErrorResponse: Data coupling. Populates code, message and details.
 * Cohesion: Functional. Single exception-to-HTTP translation handler.
 */
/**
 * Turns every AimsException into an HTTP answer with an ErrorResponse body (Lab 06, 4.10.11).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Map<String, HttpStatus> DEFAULT_STATUS_BY_CODE = Map.of(
            "NOT_FOUND", HttpStatus.NOT_FOUND,
            "FORBIDDEN", HttpStatus.FORBIDDEN,
            "LIMIT_EXCEEDED", HttpStatus.UNPROCESSABLE_ENTITY,
            "CONFLICT", HttpStatus.CONFLICT,
            "INSUFFICIENT_STOCK", HttpStatus.CONFLICT,
            "PAYMENT_ERROR", HttpStatus.BAD_GATEWAY);

    private final Map<String, HttpStatus> statusByCode;

    @Autowired
    public ApiExceptionHandler() {
        this(DEFAULT_STATUS_BY_CODE);
    }

    public ApiExceptionHandler(Map<String, HttpStatus> statusByCode) {
        this.statusByCode = Map.copyOf(statusByCode);
    }

    @ExceptionHandler(AimsException.class)
    public ResponseEntity<ErrorResponse> handleAims(AimsException e) {
        HttpStatus status = statusByCode.getOrDefault(e.getCode(), HttpStatus.BAD_REQUEST);
        ErrorResponse body = new ErrorResponse(e.getCode(), e.getMessage());
        body.setDetails(e.getDetails());
        return ResponseEntity.status(status).body(body);
    }
}
