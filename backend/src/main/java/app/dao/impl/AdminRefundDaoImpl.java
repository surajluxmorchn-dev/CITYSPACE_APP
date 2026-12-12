
package app.dao.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminRefundDao;
import app.entity.BookingCancellation;
import app.entity.Payment;
import app.entity.PaymentRefund;
import app.mapper.BookingCancellationRowMapper;
import app.mapper.PaymentRefundRowMapper;
import app.mapper.PaymentRowMapper;

@Repository
public class AdminRefundDaoImpl implements AdminRefundDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PaymentRefundRowMapper refundRowMapper;

    @Autowired
    private PaymentRowMapper paymentRowMapper;
    
    @Autowired 
    private BookingCancellationRowMapper cancellationRowMapper;
    
    @Value("${cancellation.getAllRequests}")
    private String getAllRequestsQuery;

    @Value("${paymentRefund.save}")
    private String saveRefundSql;

    @Value("${paymentRefund.getById}")
    private String getRefundByIdSql;

    @Value("${paymentRefund.getByRazorpayId}")
    private String getRefundByRazorpayIdSql;

    @Value("${paymentRefund.updateStatus}")
    private String updateRefundStatusSql;

    @Value("${paymentRefund.getRefundedAmount}")
    private String getRefundedAmountSql;

    @Value("${payment.getPaymentByIdForUpdate}")
    private String getPaymentByIdForUpdateSql;

    @Value("${paymentRefund.getLatestRefundId}")
    private String getLatestRefundIdQuery;
    
    @Value("${cancellation.getRequestById}")
    private String getRequestByIdQuery;
    
    @Value("${payment.getSuccessfulPaymentByBookingId}")
    private String getSuccessfulPaymentByBookingIdQuery;

    @Value("${cancellation.getRequestByIdForUpdate}")
    private String getCancellationByIdForUpdateQuery;

    @Value("${cancellation.updateAfterRefund}")
    private String updateCancellationAfterRefundQuery;
    
    @Value("${cancellation.rejectRequest}")
    private String rejectCancellationQuery;

    @Override
    public int saveRefund(PaymentRefund refund) {

        return jdbcTemplate.update(
                saveRefundSql,
                refund.getRefundId(),
                refund.getPaymentId(),
                refund.getRazorpayRefundId(),
                refund.getRefundAmount(),
                refund.getCurrency(),
                refund.getRefundStatus(),
                refund.getRefundReason(),
                refund.getCreatedBy(),
                refund.getCreatedAt(),
                refund.getUpdatedAt()
        );
    }

    @Override
    public PaymentRefund getRefundById(String refundId) {

        return jdbcTemplate.queryForObject(
                getRefundByIdSql,
                refundRowMapper,
                refundId
        );
    }

    @Override
    public PaymentRefund getRefundByRazorpayId(String razorpayRefundId) {

        return jdbcTemplate.queryForObject(
                getRefundByRazorpayIdSql,
                refundRowMapper,
                razorpayRefundId
        );
    }

    @Override
    public int updateRefundStatus(
            String razorpayRefundId,
            String refundStatus) {

        return jdbcTemplate.update(
                updateRefundStatusSql,
                refundStatus,
                LocalDateTime.now(),
                razorpayRefundId
        );
    }

    @Override
    public BigDecimal getRefundedAmountByPaymentId(String paymentId) {

        BigDecimal amount = jdbcTemplate.queryForObject(
                getRefundedAmountSql,
                BigDecimal.class,
                paymentId
        );

        return amount != null ? amount : BigDecimal.ZERO;
    }

    @Override
    public Payment getPaymentByIdForUpdate(String paymentId) {

        return jdbcTemplate.queryForObject(
                getPaymentByIdForUpdateSql,
                paymentRowMapper,
                paymentId
        );
    }

    @Override
    public String getLatestRefundId() {
        try {
            return jdbcTemplate.queryForObject(
                getLatestRefundIdQuery,
                String.class
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
    
    @Override
    public List<BookingCancellation> getAllCancellationRequests(
            String status, String userId) {

        return jdbcTemplate.query(
                getAllRequestsQuery,
                cancellationRowMapper,
                status, status,
                userId, userId);
    }
    
    @Override
    public BookingCancellation getCancellationById(
            String cancellationId) {

        List<BookingCancellation> cancellations =
                jdbcTemplate.query(
                        getRequestByIdQuery,
                        cancellationRowMapper,
                        cancellationId);

        return cancellations.isEmpty()
                ? null
                : cancellations.get(0);
    }
    
    @Override
    public Payment getSuccessfulPaymentByBookingId(String bookingId) {

        List<Payment> payments = jdbcTemplate.query(
                getSuccessfulPaymentByBookingIdQuery,
                paymentRowMapper,
                bookingId);

        return payments.isEmpty() ? null : payments.get(0);
    }

    @Override
    public BookingCancellation getCancellationByIdForUpdate(
            String cancellationId) {

        List<BookingCancellation> cancellations =
                jdbcTemplate.query(
                        getCancellationByIdForUpdateQuery,
                        cancellationRowMapper,
                        cancellationId);

        return cancellations.isEmpty()
                ? null
                : cancellations.get(0);
    }

    @Override
    public int updateCancellationAfterRefund(
            String cancellationId,
            String refundId,
            BigDecimal refundAmount,
            String cancellationStatus,
            String adminId) {

        return jdbcTemplate.update(
                updateCancellationAfterRefundQuery,
                cancellationStatus,
                refundId,
                refundAmount,
                adminId,
                cancellationId);
    }
    
    @Override
    public int rejectCancellation(
            String cancellationId,
            String adminId,
            String rejectionReason) {

        return jdbcTemplate.update(
                rejectCancellationQuery,
                rejectionReason,
                adminId,
                cancellationId);
    }
}

