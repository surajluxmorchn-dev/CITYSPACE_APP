package app.dao;


import java.math.BigDecimal;
import java.util.List;

import app.entity.BookingCancellation;
import app.entity.Payment;
import app.entity.PaymentRefund;

public interface AdminRefundDao {
	    
	    int saveRefund(PaymentRefund refund);
	
	    PaymentRefund getRefundById(String refundId);

	    PaymentRefund getRefundByRazorpayId(String razorpayRefundId);

	    int updateRefundStatus(String razorpayRefundId, String refundStatus);
	    
	    BigDecimal getRefundedAmountByPaymentId(String paymentId);
	    
	    Payment getPaymentByIdForUpdate(String paymentId);
	    
	    String getLatestRefundId();
	    
	    List<BookingCancellation> getAllCancellationRequests(
	            String status, String userId);
	    
	    BookingCancellation getCancellationById(String cancellationId);
	    
	    Payment getSuccessfulPaymentByBookingId(String bookingId);

	    BookingCancellation getCancellationByIdForUpdate(
	            String cancellationId);

	    int updateCancellationAfterRefund(
	            String cancellationId,
	            String refundId,
	            BigDecimal refundAmount,
	            String cancellationStatus,
	            String adminId);
	    
	    int rejectCancellation(
	            String cancellationId,
	            String adminId,
	            String rejectionReason);
}
