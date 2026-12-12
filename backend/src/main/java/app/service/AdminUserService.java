package app.service;

import java.time.LocalDate;

import app.dto.AdminUserBookingResponse;
import app.dto.AdminUserListResponse;
import app.dto.AdminUserPaymentHistoryResponse;
import app.dto.AdminUserResponse;


public interface AdminUserService {

	AdminUserListResponse getAllUsers(
	        String search,
	        String status,
	        LocalDate fromDate,
	        LocalDate toDate);
	
	
	AdminUserResponse getUserDetails(String userId);
	
	String updateUserStatus(String userId, String status);
	
	String deleteUser(String userId);
	
	AdminUserBookingResponse getUserBookingHistory(
	        String userId,
	        String search,
	        String category,
	        String bookingStatus,
	        LocalDate fromDate,
	        LocalDate toDate
	);
	
	AdminUserPaymentHistoryResponse getUserPaymentHistory(
	        String userId,
	        String search,
	        String paymentType,
	        String paymentStatus,
	        LocalDate fromDate,
	        LocalDate toDate
	       
	);
}