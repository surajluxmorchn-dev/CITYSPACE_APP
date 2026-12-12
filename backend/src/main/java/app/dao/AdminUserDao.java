package app.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import app.dto.AdminBookingHistoryResponse;
import app.dto.BookingSummaryResponse;
import app.entity.Booking;
import app.entity.Event;
import app.entity.Payment;
import app.entity.User;
import app.entity.Vendor;

public interface AdminUserDao {

	List<User> getAllUsers(
	        String search,
	      
	        String status,
	        LocalDate fromDate,
	        LocalDate toDate);
	
	User getUserDetails(String userId);
	
	int updateUserStatus(String userId, String status);
	
	int deleteUser(String userId);
	
	Long getUserBookingCount(String userId);
	
	BookingSummaryResponse getUserBookingSummary(String userId);

	public List<Booking> getUserBookingHistory(
            String userId,
            String search,
            String category,
            String bookingStatus,
            LocalDate fromDate,
            LocalDate toDate) ;
	
	Vendor getVendorDetails(String vendorId);
	
	Event getEventDetails(String eventId);

	
	List<Payment> getUserPaymentHistory(
	        String userId,
	        String search,
	        String paymentType,
	        String paymentStatus,
	        LocalDateTime fromDate,
	        LocalDateTime toDate
	       
	);

	Long getFilteredPaymentCount(
	        String userId,
	        String search,
	        String paymentType,
	        String paymentStatus,
	        LocalDateTime fromDate,
	        LocalDateTime toDate
	);

	Long getTotalTransactions(String userId);

	Long getSuccessfulPayments(String userId);

	Long getPendingPayments(String userId);

	Long getFailedPayments(String userId);

}
