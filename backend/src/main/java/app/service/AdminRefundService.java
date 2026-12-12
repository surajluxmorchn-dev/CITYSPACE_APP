package app.service;

import java.util.List;

import app.dto.PaymentRefundRequest;
import app.dto.PaymentRefundResponse;
import app.entity.BookingCancellation;

public interface AdminRefundService {
	 PaymentRefundResponse initiateRefund(
	            PaymentRefundRequest request,
	            String adminId);

	    PaymentRefundResponse getRefundById(
	            String refundId);
	    
	    List<BookingCancellation> getAllCancellationRequests(
	            String status, String userId);
	    
	    BookingCancellation getCancellationById(String cancellationId);
	    
	    void approveCancellation(
	            String cancellationId,
	            String adminId);
	    
	    void rejectCancellation(
	            String cancellationId,
	            String adminId,
	            String rejectionReason);
}
