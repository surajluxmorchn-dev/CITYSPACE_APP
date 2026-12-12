package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

import app.dao.impl.AdminRefundDaoImpl;
import app.dto.PaymentRefundRequest;
import app.dto.PaymentRefundResponse;
import app.entity.BookingCancellation;
import app.entity.Payment;
import app.entity.PaymentRefund;
import app.exception.BookingNotFoundException;
import app.exception.PaymentNotFoundException;
import app.exception.SuccessfulPaymentNotFoundException;
import app.exception.RazorpayRefundException;
import app.exception.RefundNotAllowedException;
import app.service.AdminRefundService;

@Service
public class AdminRefundServiceImpl implements AdminRefundService {

    private static final Logger log =
            LoggerFactory.getLogger(AdminRefundServiceImpl.class);

    private final AdminRefundDaoImpl adminDao;
    private final RazorpayClient razorpayClient;

    public AdminRefundServiceImpl(AdminRefundDaoImpl adminDao,
                                  RazorpayClient razorpayClient) {
        this.adminDao = adminDao;
        this.razorpayClient = razorpayClient;
    }

    @Override
    @Transactional
    public PaymentRefundResponse initiateRefund(
            PaymentRefundRequest request,
            String adminId) {

        // 1. Validate request
        if (request == null) {
            throw new IllegalArgumentException(
                    "Refund request is required");
        }

        if (request.getPaymentId() == null
                || request.getPaymentId().isBlank()) {
            throw new IllegalArgumentException(
                    "Payment ID is required");
        }

        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin ID is required");
        }

        String paymentId = request.getPaymentId().trim();
        adminId = adminId.trim();

        // 2. Retrieve and lock payment
        Payment payment;

        try {
            payment = adminDao.getPaymentByIdForUpdate(paymentId);
        } catch (EmptyResultDataAccessException ex) {
            throw new PaymentNotFoundException(
                    "Payment not found with ID: " + paymentId);
        }

        if (payment == null) {
            throw new PaymentNotFoundException(
                    "Payment not found with ID: " + paymentId);
        }

        // 3. Validate payment status
        if (!"SUCCESS".equalsIgnoreCase(
                payment.getPaymentStatus())) {
            throw new RefundNotAllowedException(
                    "Refund can only be initiated for successful payments. "
                    + "Current payment status: "
                    + payment.getPaymentStatus());
        }

        // 4. Validate Razorpay payment ID
        if (payment.getRazorpayPaymentId() == null
                || payment.getRazorpayPaymentId().isBlank()) {
            throw new RefundNotAllowedException(
                    "Razorpay payment ID is not available "
                    + "for payment: " + paymentId);
        }

        String razorpayPaymentId =
                payment.getRazorpayPaymentId().trim();

        // 5. Validate payment amount and currency
        if (payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RefundNotAllowedException(
                    "Payment amount is invalid");
        }

        if (payment.getCurrency() == null
                || !"INR".equalsIgnoreCase(payment.getCurrency())) {
            throw new RefundNotAllowedException(
                    "Only INR payments are supported for refunds");
        }

        // 6. Calculate already refunded amount
        BigDecimal alreadyRefunded =
                adminDao.getRefundedAmountByPaymentId(paymentId);

        if (alreadyRefunded == null) {
            alreadyRefunded = BigDecimal.ZERO;
        }

        // 7. Calculate remaining refundable amount
        BigDecimal remainingAmount =
                payment.getAmount().subtract(alreadyRefunded);

        if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RefundNotAllowedException(
                    "This payment has already been fully refunded");
        }

        // 8. Determine refund amount
        BigDecimal refundAmount =
                request.getAmount() == null
                        ? remainingAmount
                        : request.getAmount();

        try {
            refundAmount = refundAmount.setScale(
                    2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Refund amount cannot have more than two decimal places");
        }

        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Refund amount must be greater than zero");
        }

        if (refundAmount.compareTo(remainingAmount) > 0) {
            throw new RefundNotAllowedException(
                    "Refund amount exceeds remaining refundable balance: "
                    + remainingAmount);
        }

        // 9. Generate CitySpace refund ID
        String refundId = generateRefundId();

        // 10. Convert INR to paise
        long amountInPaise;

        try {
            amountInPaise = refundAmount
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Invalid refund amount conversion");
        }

        // 11. Prepare Razorpay refund request
        JSONObject refundRequest = new JSONObject();

        refundRequest.put("amount", amountInPaise);
        refundRequest.put("speed", "normal");

        JSONObject notes = new JSONObject();

        notes.put("cityspaceRefundId", refundId);
        notes.put("paymentId", paymentId);

        if (request.getReason() != null
                && !request.getReason().isBlank()) {
            notes.put("reason", request.getReason().trim());
        }

        refundRequest.put("notes", notes);

        // 12. Initiate refund through Razorpay
        Refund razorpayRefund;

        try {

            log.info(
                    "Initiating Razorpay refund. CitySpace payment ID: {}, "
                    + "Razorpay payment ID: {}, Amount: {} paise",
                    paymentId,
                    razorpayPaymentId,
                    amountInPaise);

            razorpayRefund = razorpayClient.payments.refund(
                    razorpayPaymentId,
                    refundRequest);

        } catch (RazorpayException ex) {
            log.error("Razorpay refund request failed for payment ID: {}. Verify gateway status before retrying.", paymentId, ex);
            throw new RazorpayRefundException(
                    "Unable to confirm refund through Razorpay. Verify refund status before retrying.");
        }

        // 13. Validate Razorpay response
        String razorpayRefundId =
                razorpayRefund.get("id") == null
                        ? null
                        : razorpayRefund.get("id").toString();

        String razorpayStatus =
                razorpayRefund.get("status") == null
                        ? null
                        : razorpayRefund.get("status").toString();

        if (razorpayRefundId == null
                || razorpayRefundId.isBlank()
                || razorpayStatus == null
                || razorpayStatus.isBlank()) {

            log.error(
                    "Razorpay returned an incomplete refund response "
                    + "for payment ID: {}",
                    paymentId);

            throw new RazorpayRefundException(
                    "Razorpay returned an incomplete refund response. "
                    + "Please verify the refund status before retrying.");
        }

        // 14. Save refund details
        PaymentRefund refund = new PaymentRefund();

        refund.setRefundId(refundId);
        refund.setPaymentId(paymentId);
        refund.setRazorpayRefundId(razorpayRefundId);
        refund.setRefundAmount(refundAmount);
        refund.setCurrency(payment.getCurrency());

        refund.setRefundStatus(
                razorpayStatus.toUpperCase(Locale.ROOT));

        refund.setRefundReason(request.getReason());
        refund.setCreatedBy(adminId);
        refund.setCreatedAt(LocalDateTime.now());
        refund.setUpdatedAt(LocalDateTime.now());

        adminDao.saveRefund(refund);

        // 15. Prepare response
        return toResponse(refund);
    }

    // =====================================================
    // 2. GENERATE REFUND ID
    // =====================================================

    private String generateRefundId() {

        String latestId = adminDao.getLatestRefundId();

        int nextNumber = 1;

        if (latestId != null && latestId.startsWith("CSRFND")) {

            nextNumber = Integer.parseInt(
                    latestId.substring(6)) + 1;
        }

        return String.format("CSRFND%03d", nextNumber);
    }

    // =====================================================
    // 3. GET REFUND BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public PaymentRefundResponse getRefundById(String refundId) {

        if (refundId == null || refundId.isBlank()) {
            throw new IllegalArgumentException(
                    "Refund ID is required");
        }

        PaymentRefund refund;

        try {
            refund = adminDao.getRefundById(refundId.trim());

        } catch (EmptyResultDataAccessException ex) {
            throw new PaymentNotFoundException(
                    "Refund not found with ID: " + refundId);
        }

        if (refund == null) {
            throw new PaymentNotFoundException(
                    "Refund not found with ID: " + refundId);
        }

        return toResponse(refund);
    }

    // =====================================================
    // 4. GET ALL CANCELLATION REQUESTS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<BookingCancellation> getAllCancellationRequests(
            String status,
            String userId) {

        if (status != null && !status.isBlank()) {

            status = status.trim().toUpperCase(Locale.ROOT);

            if (!List.of(
                    "PENDING",
                    "APPROVED",
                    "REJECTED",
                    "REFUND_PENDING",
                    "REFUND_FAILED",
                    "COMPLETED").contains(status)) {

                throw new IllegalArgumentException(
                        "Invalid cancellation status: " + status);
            }

        } else {
            status = null;
        }

        if (userId != null) {
            userId = userId.trim();

            if (userId.isBlank()) {
                userId = null;
            }
        }

        return adminDao.getAllCancellationRequests(status, userId);
    }

    // =====================================================
    // 5. GET CANCELLATION BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public BookingCancellation getCancellationById(
            String cancellationId) {

        if (cancellationId == null || cancellationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Cancellation ID is required");
        }

        BookingCancellation cancellation =
                adminDao.getCancellationById(cancellationId.trim());

        if (cancellation == null) {
            throw new BookingNotFoundException(
                    "Cancellation request not found: " + cancellationId);
        }

        return cancellation;
    }

    // =====================================================
    // 6. APPROVE CANCELLATION AND INITIATE REFUND
    // =====================================================

    @Override
    @Transactional
    public void approveCancellation(
            String cancellationId,
            String adminId) {

        // 1. Validate input

        if (cancellationId == null || cancellationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Cancellation ID is required");
        }

        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin ID is required");
        }

        cancellationId = cancellationId.trim();
        adminId = adminId.trim();

        // 2. Lock cancellation request

        BookingCancellation cancellation =
                adminDao.getCancellationByIdForUpdate(cancellationId);

        if (cancellation == null) {
            throw new BookingNotFoundException(
                    "Cancellation request not found: " + cancellationId);
        }

        // 3. Validate cancellation status

        if (!"PENDING".equalsIgnoreCase(
                cancellation.getCancellationStatus())) {

            throw new RefundNotAllowedException(
                    "Only PENDING cancellation requests can be approved. "
                    + "Current status: "
                    + cancellation.getCancellationStatus());
        }

        // 4. Validate booking ID

        if (cancellation.getBookingId() == null
                || cancellation.getBookingId().isBlank()) {

            throw new RefundNotAllowedException(
                    "Booking ID is missing in cancellation request");
        }

        // 5. Find successful payment for booking

        Payment payment =
                adminDao.getSuccessfulPaymentByBookingId(
                        cancellation.getBookingId());

        if (payment == null) {

            throw new SuccessfulPaymentNotFoundException(
                    "No successful payment found for booking: "
                    + cancellation.getBookingId()
                    + ". Please verify the payment record.");
        }

        // 6. Prepare refund request

        PaymentRefundRequest refundRequest =
                new PaymentRefundRequest();

        refundRequest.setPaymentId(payment.getPaymentId());

        // Null amount means full remaining refundable amount.
        refundRequest.setAmount(null);

        refundRequest.setReason(
                cancellation.getCancellationReason());

        // 7. Initiate refund using existing refund method

        PaymentRefundResponse refundResponse =
                initiateRefund(refundRequest, adminId);

        if (refundResponse == null
                || refundResponse.getRefundId() == null) {

            throw new RazorpayRefundException(
                    "Refund response is not available. "
                    + "Cancellation cannot be completed.");
        }

        // 8. Determine cancellation status

        String refundStatus = refundResponse.getRefundStatus();

        String cancellationStatus;

        if ("PROCESSED".equalsIgnoreCase(refundStatus)) {

            cancellationStatus = "COMPLETED";

        } else if ("PENDING".equalsIgnoreCase(refundStatus)) {

            cancellationStatus = "REFUND_PENDING";

        } else if ("FAILED".equalsIgnoreCase(refundStatus)) {

            cancellationStatus = "REFUND_FAILED";

        } else {

            // Unknown gateway status must not complete cancellation.
            cancellationStatus = "REFUND_PENDING";

            log.warn(
                    "Unrecognized Razorpay refund status: {} for refund ID: {}",
                    refundStatus,
                    refundResponse.getRefundId());
        }

        // 9. Update cancellation record

        int updated = adminDao.updateCancellationAfterRefund(
                cancellationId,
                refundResponse.getRefundId(),
                refundResponse.getRefundAmount(),
                cancellationStatus,
                adminId);

        if (updated == 0) {

            throw new RefundNotAllowedException(
                    "Unable to update cancellation request after refund initiation");
        }

        log.info(
                "Cancellation {} updated to {}. Refund ID: {}",
                cancellationId,
                cancellationStatus,
                refundResponse.getRefundId());
    }

    // =====================================================
    // 7. REJECT CANCELLATION
    // =====================================================

    @Override
    @Transactional
    public void rejectCancellation(
            String cancellationId,
            String adminId,
            String rejectionReason) {

        // 1. Validate cancellation ID

        if (cancellationId == null || cancellationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Cancellation ID is required");
        }

        // 2. Validate admin ID

        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin ID is required");
        }

        // 3. Validate rejection reason

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason is required");
        }

        cancellationId = cancellationId.trim();
        adminId = adminId.trim();
        rejectionReason = rejectionReason.trim();

        // 4. Lock cancellation request

        BookingCancellation cancellation =
                adminDao.getCancellationByIdForUpdate(cancellationId);

        if (cancellation == null) {
            throw new BookingNotFoundException(
                    "Cancellation request not found: " + cancellationId);
        }

        // 5. Only pending requests can be rejected

        if (!"PENDING".equalsIgnoreCase(
                cancellation.getCancellationStatus())) {

            throw new RefundNotAllowedException(
                    "Only PENDING cancellation requests can be rejected. "
                    + "Current status: "
                    + cancellation.getCancellationStatus());
        }

        // 6. Update cancellation status

        int updated = adminDao.rejectCancellation(
                cancellationId,
                adminId,
                rejectionReason);

        if (updated == 0) {

            throw new RefundNotAllowedException(
                    "Unable to reject cancellation request. "
                    + "Please try again.");
        }

        log.info(
                "Cancellation {} rejected by admin {}",
                cancellationId,
                adminId);
    }

    private PaymentRefundResponse toResponse(PaymentRefund refund) {
        PaymentRefundResponse response =
                new PaymentRefundResponse();

        response.setRefundId(refund.getRefundId());
        response.setPaymentId(refund.getPaymentId());
        response.setRazorpayRefundId(refund.getRazorpayRefundId());
        response.setRefundAmount(refund.getRefundAmount());
        response.setCurrency(refund.getCurrency());
        response.setRefundStatus(refund.getRefundStatus());
        response.setRefundReason(refund.getRefundReason());
        response.setCreatedBy(refund.getCreatedBy());
        response.setCreatedAt(refund.getCreatedAt());

        return response;
    }
}
