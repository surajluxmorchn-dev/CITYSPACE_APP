package app.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import jakarta.validation.ConstraintViolationException;
import app.dto.ApiResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiResponseDto<Void>> failure(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiResponseDto.failure(status.value(), message));
    }

    private String message(Exception ex, String fallback) {
        return ex.getMessage() == null || ex.getMessage().isBlank() ? fallback : ex.getMessage();
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        BadRequestException.class,
        InvalidUserActionException.class,
        InvalidCouponException.class,
        InvalidDiscountException.class,
        InvalidValidityException.class,
        InvalidDiningRequestException.class,
        InvalidBookingDateException.class,
        InvalidGuestCountException.class,
        PaymentVerificationException.class,
        InvalidCouponRequestException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleBadRequest(Exception ex) {
        return failure(HttpStatus.BAD_REQUEST, message(ex, "Invalid request"));
    }

    @ExceptionHandler({
        UnauthorizedException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleUnauthorized(Exception ex) {
        return failure(HttpStatus.UNAUTHORIZED, message(ex, "Authentication required"));
    }

    @ExceptionHandler({
        ForbiddenException.class,
        AccessDeniedException.class,
        PaymentOwnershipException.class,
        BookingCancellationNotAllowedException.class,
        InvalidBookingStatusException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleForbidden(Exception ex) {
        return failure(HttpStatus.FORBIDDEN, message(ex, "Access denied"));
    }

    @ExceptionHandler({
        ResourceNotFoundException.class,
        UserIdNotFoundException.class,
        VendorNotFoundException.class,
        RestaurantDetailsNotFoundException.class,
        RestaurantTableNotFoundException.class,
        OfferNotFoundException.class,
        OpeningHoursNotFoundException.class,
        TimeSlotNotFoundException.class,
        EventNotAvailableException.class,
        DiningEventNotAvailableException.class,
        VendorNotAvailableException.class,
        SlotNotAvailableException.class,
        ReviewNotFoundException.class,
        BookingNotFoundException.class,
        PaymentNotFoundException.class,
        SuccessfulPaymentNotFoundException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleNotFound(Exception ex) {
        return failure(HttpStatus.NOT_FOUND, message(ex, "Resource not found"));
    }

    @ExceptionHandler({
        DuplicateVendorException.class,
        DuplicateResourceException.class,
        UsageLimitExceededException.class,
        RedemptionException.class,
        InvalidStatusException.class,
        DiningConflictException.class,
        TableNotAvailableException.class,
        BookingNotAvailableException.class,
        Ticketraiseexception.class,
        PaymentNotPendingException.class,
        CancellationAlreadyExistsException.class,
        RefundNotAllowedException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleConflict(Exception ex) {
        return failure(HttpStatus.CONFLICT, message(ex, "Resource conflict"));
    }

    @ExceptionHandler({
        SlotExpiredException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleGone(Exception ex) {
        return failure(HttpStatus.GONE, message(ex, "Slot expired"));
    }

    @ExceptionHandler({
        CouponExpiredException.class,
        CouponInactiveException.class,
        CouponNotStartedException.class,
        MinimumOrderValueException.class,
        CouponNotApplicableException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleCouponValidation(Exception ex) {
        return failure(HttpStatus.UNPROCESSABLE_ENTITY, message(ex, "Coupon is not eligible"));
    }

    @ExceptionHandler({
        WishlistException.class
    })
    public ResponseEntity<ApiResponseDto<Void>> handleWishlist(Exception ex) {
        return failure(HttpStatus.CONFLICT, message(ex, "Wishlist conflict"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.merge(e.getField(),
                e.getDefaultMessage() == null ? "Invalid value" : e.getDefaultMessage(), (a, b) -> a + ", " + b));
        ex.getBindingResult().getGlobalErrors().forEach(e -> errors.merge(e.getObjectName(),
                e.getDefaultMessage() == null ? "Invalid request" : e.getDefaultMessage(), (a, b) -> a + ", " + b));
        return ResponseEntity.badRequest().body(ApiResponseDto.failure(400, "Validation failed", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseDto<Map<String, String>>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(e -> errors.merge(e.getPropertyPath().toString(), e.getMessage(), (a, b) -> a + ", " + b));
        return ResponseEntity.badRequest().body(ApiResponseDto.failure(400, "Request validation failed", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleInvalidJson(HttpMessageNotReadableException ex) {
        return failure(HttpStatus.BAD_REQUEST, "Invalid JSON request, field format or enum value");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return failure(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + ex.getName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return failure(HttpStatus.BAD_REQUEST, "Required parameter is missing: " + ex.getParameterName());
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMissingHeader(MissingRequestHeaderException ex) {
        return failure(HttpStatus.BAD_REQUEST, "Required header is missing: " + ex.getHeaderName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(ex.getHeaders())
                .body(ApiResponseDto.failure(405, "HTTP method is not supported"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).headers(ex.getHeaders())
                .body(ApiResponseDto.failure(415, "Unsupported request content type"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleEndpointNotFound(NoResourceFoundException ex) {
        return failure(HttpStatus.NOT_FOUND, "Requested API endpoint not found");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleDuplicateKey(DuplicateKeyException ex) {
        return failure(HttpStatus.CONFLICT, "Record already exists");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        logger.warn("Database integrity violation", ex);
        return failure(HttpStatus.CONFLICT, "Operation violates database constraints");
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleEmptyResult(EmptyResultDataAccessException ex) {
        return failure(HttpStatus.NOT_FOUND, "Requested record not found");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleOptimisticLock(OptimisticLockingFailureException ex) {
        return failure(HttpStatus.CONFLICT, "Record has been modified. Refresh and try again.");
    }

    @ExceptionHandler(CannotAcquireLockException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleDatabaseLock(CannotAcquireLockException ex) {
        logger.warn("Database lock acquisition failed", ex);
        return failure(HttpStatus.SERVICE_UNAVAILABLE, "Operation is temporarily busy. Please try again.");
    }

    @ExceptionHandler({DataAccessException.class, DatabaseOperationException.class})
    public ResponseEntity<ApiResponseDto<Void>> handleDatabaseException(Exception ex) {
        logger.error("Database operation failed", ex);
        return failure(HttpStatus.INTERNAL_SERVER_ERROR, "Database operation failed");
    }

    @ExceptionHandler(RazorpayRefundException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleRazorpayRefund(RazorpayRefundException ex) {
        logger.error("Refund gateway operation failed", ex);
        return failure(HttpStatus.BAD_GATEWAY, "Unable to confirm refund through Razorpay. Verify refund status before retrying.");
    }

    @ExceptionHandler({IllegalStateException.class, DiningOperationException.class, PaymentProcessingException.class})
    public ResponseEntity<ApiResponseDto<Void>> handleOperationFailure(Exception ex) {
        logger.error("Operation failed", ex);
        return failure(HttpStatus.INTERNAL_SERVER_ERROR, "Operation failed. Please contact support if the issue persists.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<Void>> handleGeneralException(Exception ex) {
        logger.error("Unexpected server error", ex);
        return failure(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later.");
    }

    // Existing nested exception classes retained for import compatibility.

    public static class ResourceNotFoundException extends RuntimeException {

        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class UserIdNotFoundException extends RuntimeException {

        public UserIdNotFoundException(String message) {
            super(message);
        }
    }

    public static class BadRequestException extends RuntimeException {

        public BadRequestException(String message) {
            super(message);
        }
    }

    public static class InvalidUserActionException extends RuntimeException {

        public InvalidUserActionException(String message) {
            super(message);
        }
    }

    public static class DuplicateResourceException extends RuntimeException {

        public DuplicateResourceException(String message) {
            super(message);
        }
    }

    public static class InvalidCouponException extends RuntimeException {

        public InvalidCouponException(String message) {
            super(message);
        }
    }

    public static class CouponExpiredException extends RuntimeException {

        public CouponExpiredException(String message) {
            super(message);
        }
    }

    public static class CouponInactiveException extends RuntimeException {

        public CouponInactiveException(String message) {
            super(message);
        }
    }

    public static class CouponNotStartedException extends RuntimeException {

        public CouponNotStartedException(String message) {
            super(message);
        }
    }

    public static class UsageLimitExceededException extends RuntimeException {

        public UsageLimitExceededException(String message) {
            super(message);
        }
    }

    public static class InvalidDiscountException extends RuntimeException {

        public InvalidDiscountException(String message) {
            super(message);
        }
    }

    public static class InvalidValidityException extends RuntimeException {

        public InvalidValidityException(String message) {
            super(message);
        }
    }

    public static class MinimumOrderValueException extends RuntimeException {

        public MinimumOrderValueException(String message) {
            super(message);
        }
    }

    public static class CouponNotApplicableException extends RuntimeException {

        public CouponNotApplicableException(String message) {
            super(message);
        }
    }

    public static class RedemptionException extends RuntimeException {

        public RedemptionException(String message) {
            super(message);
        }
    }

    public static class InvalidStatusException extends RuntimeException {

        public InvalidStatusException(String message) {
            super(message);
        }
    }

    public static class UnauthorizedException extends RuntimeException {

        public UnauthorizedException(String message) {
            super(message);
        }
    }

    public static class ForbiddenException extends RuntimeException {

        public ForbiddenException(String message) {
            super(message);
        }
    }
}
