package backend.controls;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import backend.dto.ErrorResponse;
import backend.exceptions.AimsException;
import backend.exceptions.InvalidSearchCriteriaException;
import backend.exceptions.ProductNotFoundException;

/**
 * Turns every AimsException into an HTTP answer with an ErrorResponse body (Lab 06, 4.10.11).
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** Every other AimsException; the HTTP status follows its code. */
    @ExceptionHandler(AimsException.class)
    public ResponseEntity<ErrorResponse> handleAims(AimsException e) {
        HttpStatus status = switch (e.getCode()) {
            case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "LIMIT_EXCEEDED" -> HttpStatus.UNPROCESSABLE_ENTITY;
            case "CONFLICT", "INSUFFICIENT_STOCK" -> HttpStatus.CONFLICT;
            case "PAYMENT_ERROR" -> HttpStatus.BAD_GATEWAY;
            default -> HttpStatus.BAD_REQUEST;
        };
        ErrorResponse body = new ErrorResponse(e.getCode(), e.getMessage());
        body.setDetails(e.getDetails());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(AimsException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(InvalidSearchCriteriaException.class)
    public ResponseEntity<ErrorResponse> handleValidation(AimsException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(e.getCode(), e.getMessage()));
    }
}
