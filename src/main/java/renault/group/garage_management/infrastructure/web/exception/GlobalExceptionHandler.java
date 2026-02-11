package renault.group.garage_management.infrastructure.web.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import renault.group.garage_management.domain.exception.BusinessException;
import renault.group.garage_management.domain.exception.ResourceNotFoundException;

import java.time.LocalDateTime;

/**
 * Global exception handler for the REST API.
 * <p>
 * Main mapping:
 * <ul>
 *   <li>{@link ResourceNotFoundException} -> HTTP 404</li>
 *   <li>{@link BusinessException} -> HTTP 400</li>
 *   <li>{@link Exception} (fallback) -> HTTP 500</li>
 * </ul>
 *
 * The error response is a JSON object containing: status, message, timestamp.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles cases where a requested resource (e.g., vehicle, garage) is not found.
     *
     * @param ex missing resource exception
     * @return 404 with an {@link ErrorResponse} body
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles business logic exceptions, such as validation errors or rule violations.
     *
     * @param ex business exception (validation/business rules)
     * @return 400 with an {@link ErrorResponse} body
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Fallback handler for unexpected errors.
     *
     * @param ex unhandled exception
     * @return 500 with a generic message (to avoid leaking internal details)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Une erreur interne s'est produite",
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    public static class ErrorResponse {
        private int status;
        private String message;
        private LocalDateTime timestamp;

        public ErrorResponse(int status, String message, LocalDateTime timestamp) {
            this.status = status;
            this.message = message;
            this.timestamp = timestamp;
        }

        public int getStatus() {
            return status;
        }

        public String getMessage() {
            return message;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }
    }
}

