
package app.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.validation.FieldError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import app.dto.ApiResponseDto;
import app.dto.ErrorResponseDto;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalException {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GlobalException.class);

    // ==========================================
    // CUSTOM EXCEPTIONS
    // ==========================================

    public static class NotFoundException
            extends RuntimeException {

        public NotFoundException(String message) {
            super(message);
        }
    }

    public static class BadRequestException
            extends RuntimeException {

        public BadRequestException(String message) {
            super(message);
        }
    }

    public static class ConflictException
            extends RuntimeException {

        public ConflictException(String message) {
            super(message);
        }
    }

    public static class ForbiddenException
            extends RuntimeException {

        public ForbiddenException(String message) {
            super(message);
        }
    }

    public static class DocumentNotFoundException extends RuntimeException {

        public DocumentNotFoundException(String message) {
            super(message);
        }
    }

    public static class VendorNotFoundException extends RuntimeException {

        public VendorNotFoundException(String message) {
            super(message);
        }
    }

    public static class InvalidDocumentFilterException
            extends RuntimeException {

        public InvalidDocumentFilterException(String message) {
            super(message);
        }
    }

    public static class ReviewConflictException extends RuntimeException {

        public ReviewConflictException(String message) {
            super(message);
        }
    }

    public static class InvalidVendorRegistrationException
            extends RuntimeException {

        public InvalidVendorRegistrationException(String message) {
            super(message);
        }
    }

    public static class VendorRegistrationNotFoundException
            extends RuntimeException {

        public VendorRegistrationNotFoundException(String message) {
            super(message);
        }
    }

    public static class VendorRegistrationConflictException
            extends RuntimeException {

        public VendorRegistrationConflictException(String message) {
            super(message);
        }
    }

    // ==========================================
    // COMMON ERROR RESPONSE
    // ==========================================

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);
        response.put("path", request.getRequestURI());

        return ResponseEntity.status(status).body(response);
    }

    private ResponseEntity<ErrorResponseDto> buildDocumentResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponseDto(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()));
    }

    private boolean isDocumentRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/admin/document-verification")
                || path.startsWith("/api/vendors/");
    }

    private ResponseEntity<?> buildCommonResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {
        if (isDocumentRequest(request)) {
            return buildDocumentResponse(status, message, request);
        }
        return buildResponse(status, message, request);
    }

    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleDocumentNotFound(
            DocumentNotFoundException ex,
            HttpServletRequest request) {
        return buildDocumentResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(VendorNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleVendorNotFound(
            VendorNotFoundException ex,
            HttpServletRequest request) {
        return buildDocumentResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidDocumentFilterException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidDocumentFilter(
            InvalidDocumentFilterException ex,
            HttpServletRequest request) {
        return buildDocumentResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ReviewConflictException.class)
    public ResponseEntity<ErrorResponseDto> handleReviewConflict(
            ReviewConflictException ex,
            HttpServletRequest request) {
        return buildDocumentResponse(
                HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidVendorRegistrationException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleInvalidRegistration(
            InvalidVendorRegistrationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponseDto.failure(ex.getMessage()));
    }

    @ExceptionHandler(VendorRegistrationNotFoundException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleRegistrationNotFound(
            VendorRegistrationNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponseDto.failure(ex.getMessage()));
    }

    @ExceptionHandler(VendorRegistrationConflictException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleRegistrationConflict(
            VendorRegistrationConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponseDto.failure(ex.getMessage()));
    }

    // ==========================================
    // 404 - RESOURCE NOT FOUND
    // ==========================================

    @ExceptionHandler({
            NotFoundException.class,
            ResourceNotFoundException.class,
            RestaurantDetailsNotFoundException.class,
            RestaurantTableNotFoundException.class,
            OfferNotFoundException.class,
            OpeningHoursNotFoundException.class,
            TimeSlotNotFoundException.class,
            DiningEventNotAvailableException.class,
            VendorNotAvailableException.class,
            SlotNotAvailableException.class
    })
    public ResponseEntity<?> handleNotFound(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request);
    }

    // ==========================================
    // 400 - BAD REQUEST
    // ==========================================

    @ExceptionHandler({
            BadRequestException.class,
            InvalidDiningRequestException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<?> handleBadRequest(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request);
    }

    // ==========================================
    // 409 - CONFLICT
    // ==========================================

    @ExceptionHandler({
            ConflictException.class,
            DiningConflictException.class
    })
    public ResponseEntity<?> handleConflict(
            RuntimeException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request);
    }

    // ==========================================
    // 403 - FORBIDDEN
    // ==========================================

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<?> handleForbidden(
            ForbiddenException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                request);
    }

    // ==========================================
    // 400 - DTO VALIDATION
    // ==========================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(", "));

        if (message.isBlank()) {
            message = "Request validation failed";
        }

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request);
    }

    // ==========================================
    // 400 - CONSTRAINT VALIDATION
    // ==========================================

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraint(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        String message = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getMessage())
                .distinct()
                .collect(Collectors.joining(", "));

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request);
    }

    // ==========================================
    // 400 - INVALID JSON BODY
    // ==========================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON request body or enum value",
                request);
    }

    // ==========================================
    // 400 - MISSING REQUEST PARAMETER
    // ==========================================

    @ExceptionHandler(
            MissingServletRequestParameterException.class)
    public ResponseEntity<?> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                "Required parameter is missing: "
                        + ex.getParameterName(),
                request);
    }

    // ==========================================
    // 400 - INVALID PARAMETER TYPE
    // ==========================================

    @ExceptionHandler(
            MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildCommonResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: " + ex.getName(),
                request);
    }

    // ==========================================
    // 409 - DATABASE CONSTRAINT ERROR
    // ==========================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        LOGGER.error("Database constraint violation at " + request.getRequestURI(), ex);
        return buildCommonResponse(
                HttpStatus.CONFLICT,
                "Database constraint violation",
                request);
    }

    // ==========================================
    // 500 - DATABASE ACCESS ERROR
    // ==========================================

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> handleDatabaseError(
            DataAccessException ex,
            HttpServletRequest request) {

        LOGGER.error("Database operation failed at " + request.getRequestURI(), ex);
        return buildCommonResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Database operation failed",
                request);
    }

    // ==========================================
    // 500 - INTERNAL SERVER ERROR
    // ==========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(
            Exception ex,
            HttpServletRequest request) {

        LOGGER.error(
                "Unhandled request failure for {} {}",
                request.getMethod(),
                request.getRequestURI(),
                ex);
        return buildCommonResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred",
                request);
    }
}
