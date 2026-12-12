package app.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import app.controller.AdminControllers.AdminBookingController;



@RestControllerAdvice(assignableTypes = AdminBookingController.class)
public class AdminBookingExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBookingExceptionHandler.class);

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            BindException ex) {

        String message = "Invalid booking filter";
        FieldError field = ex.getBindingResult().getFieldError();

        if (field != null) {
            if (field.isBindingFailure()) {
                message = "Invalid value for " + field.getField();
            } else if (field.getDefaultMessage() != null) {
                message = field.getDefaultMessage();
            }
        }

        return ResponseEntity.badRequest()
                .body(Map.of("error", message));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleServiceError(
            ResponseStatusException ex) {

        String message = ex.getReason() == null
                ? "Invalid booking request"
                : ex.getReason();

        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of("error", message));
    }

    @ExceptionHandler({
            DataAccessException.class,
            CannotCreateTransactionException.class
    })
    public ResponseEntity<Map<String, String>> handleDatabaseError(
            RuntimeException ex) {

        log.error("Unable to read admin booking data", ex);

        return ResponseEntity.internalServerError()
                .body(Map.of("error", "Booking data unavailable"));
    }
}