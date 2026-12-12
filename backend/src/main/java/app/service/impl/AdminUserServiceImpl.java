package app.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;


import app.dao.impl.AdminUserDaoImpl;
import app.dto.AdminBookingHistoryResponse;
import app.dto.AdminPaymentHistoryResponse;
import app.dto.AdminUserBookingResponse;
import app.dto.AdminUserListResponse;
import app.dto.AdminUserPaymentHistoryResponse;
import app.dto.AdminUserResponse;
import app.dto.BookingSummaryResponse;
import app.entity.Booking;
import app.entity.Event;
import app.entity.Payment;
import app.entity.User;
import app.entity.Vendor;
import app.exception.UserIdNotFoundException;
import app.service.AdminUserService;
import app.util.UserStatus;

@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private AdminUserDaoImpl adminDao;


@Override
public AdminUserListResponse getAllUsers(
        String search,
        String status,
        LocalDate fromDate,
        LocalDate toDate) {

    List<User> users = adminDao.getAllUsers(
            search,  status, fromDate, toDate);

    List<AdminUserResponse> userList = users.stream()
            .map(user -> {
                AdminUserResponse response = new AdminUserResponse();

                response.setUserId(user.getUserId());
                response.setUserName(user.getUserName());
                response.setEmail(user.getEmail());
                response.setUserLocation(user.getUserLocation());
                response.setPhoneno(user.getPhoneno());
                response.setStatus(user.getStatus());
                response.setCreatedAt(user.getCreatedAt());
                response.setTotalBookings(
                        adminDao.getUserBookingCount(user.getUserId())
                );

                response.setTotalPayments(
                        adminDao.getUserPaymentCount(user.getUserId())
                );

                return response;
            })
            .toList();

    AdminUserListResponse responses = new AdminUserListResponse();

    responses.setTotalUsers(adminDao.getTotalUsers());
    responses.setActiveMembers(adminDao.getActiveMembers());
    responses.setInactiveMembers(adminDao.getInactiveMembers());
    responses.setUsers(userList);

    return responses;
}

@Override
public AdminUserResponse getUserDetails(String userId) {

    User user = adminDao.getUserDetails(userId);

    if (user == null) {
        throw new UserIdNotFoundException(
                "User not found with ID: " + userId);
    }

    AdminUserResponse response = new AdminUserResponse();

    response.setUserId(user.getUserId());
    response.setUserName(user.getUserName());
    response.setEmail(user.getEmail());
    response.setPhoneno(user.getPhoneno());
    response.setUserLocation(user.getUserLocation());
    response.setStatus(user.getStatus());
    response.setCreatedAt(user.getCreatedAt());

    return response;
}

@Override
public String updateUserStatus(String userId, String action) {
	
	    
	    UserStatus userStatus = UserStatus.fromAction(action);

	    // Check whether user exists
	    User user = adminDao.getUserDetails(userId);

	    if (user == null) {
	        throw new UserIdNotFoundException(
	            "User not found with ID: " + userId
	        );
	    }

	    // Update database status
	    adminDao.updateUserStatus(userId, userStatus.name());

	    return action.equalsIgnoreCase("BLOCK")
	            ? "User blocked successfully"
	            : "User unblocked successfully";
	}

@Override
public String deleteUser(String userId) {

    // Check whether user exists
    User user = adminDao.getUserDetails(userId);

    if (user == null) {
        throw new UserIdNotFoundException(
                "User not found with ID: " + userId);
    }

    // Permanently delete user
    int result = adminDao.deleteUser(userId);

    if (result == 0) {
        throw new IllegalStateException(
                "Unable to delete user");
    }

    return "User deleted permanently";
}



@Override
public AdminUserBookingResponse getUserBookingHistory(
        String userId,
        String search,
        String category,
        String bookingStatus,
        LocalDate fromDate,
        LocalDate toDate) {

    // 1. Validate user
    User user = adminDao.getUserDetails(userId);

    if (user == null) {
        throw new UserIdNotFoundException(
                "User not found with ID: " + userId);
    }

    // 2. Get overall booking summary
    BookingSummaryResponse summary =
            adminDao.getUserBookingSummary(userId);

    // 3. Get filtered booking records
    List<Booking> bookingList =
            adminDao.getUserBookingHistory(
                    userId,
                    search,
                    category,
                    bookingStatus,
                    fromDate,
                    toDate
            );

    // 4. Map booking records
    List<AdminBookingHistoryResponse> bookings =
            bookingList.stream()
                    .map(booking -> {

                        AdminBookingHistoryResponse history =
                                new AdminBookingHistoryResponse();

                        // Booking ID
                        history.setBookingId(
                                booking.getBookingId());

                        // Customer name
                        User customer =
                                adminDao.getUserDetails(
                                        booking.getUserId());

                        if (customer != null) {
                            history.setCustomerName(
                                    customer.getUserName());
                        }

                        // Event name and category
                        Event event =
                                adminDao.getEventDetails(
                                        booking.getId());

                        if (event != null) {
                            history.setEventName(
                                    event.getEventName());

                            history.setCategory(
                                    event.getCategoryName());
                        }

                        // Booking date
                        history.setBookingDate(
                                booking.getCreatedAt());

                        // Booking amount
                        history.setAmount(
                                booking.getTotalAmount());

                        // Booking status
                        history.setBookingStatus(
                                booking.getBookingStatus());

                        return history;
                    })
                    .toList();

    // 5. Prepare response
    AdminUserBookingResponse response =
            new AdminUserBookingResponse();

    response.setSummary(summary);
    response.setBookings(bookings);

    return response;
}
@Override
public AdminUserPaymentHistoryResponse getUserPaymentHistory(
        String userId,
        String search,
        String paymentType,
        String paymentStatus,
        LocalDate fromDate,
        LocalDate toDate
        ) {

    // Validate user
    User user = adminDao.getUserDetails(userId);

    if (user == null) {
        throw new UserIdNotFoundException("User not found: " + userId);
    }

    // Validate filters
    if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
        throw new IllegalArgumentException(
                "From date cannot be after to date");
    }

   

    // Normalize filters
    search = (search == null || search.isBlank()) ? null : search.trim();

    paymentType = (paymentType == null || paymentType.isBlank())
            ? null : paymentType.trim();

    paymentStatus = (paymentStatus == null || paymentStatus.isBlank())
            ? null : paymentStatus.trim();

    // Convert dates
    LocalDateTime startDateTime = fromDate != null
            ? fromDate.atStartOfDay() : null;

    LocalDateTime endDateTime = toDate != null
            ? toDate.plusDays(1).atStartOfDay() : null;

   

    // Overall summary
    AdminUserPaymentHistoryResponse response =
            new AdminUserPaymentHistoryResponse();

    response.setUserId(userId);
    response.setTotalTransactions(
            adminDao.getTotalTransactions(userId));
    response.setSuccessfulPayments(
            adminDao.getSuccessfulPayments(userId));
    response.setPendingPayments(
            adminDao.getPendingPayments(userId));
    response.setFailedPayments(
            adminDao.getFailedPayments(userId));

    // Filtered transaction count
    Long totalRecords = adminDao.getFilteredPaymentCount(
            userId, search, paymentType, paymentStatus,
            startDateTime, endDateTime);

    // Fetch filtered transactions
    List<Payment> paymentList = adminDao.getUserPaymentHistory(
            userId, search, paymentType, paymentStatus,
            startDateTime, endDateTime);

    List<AdminPaymentHistoryResponse> payments =
            paymentList.stream().map(payment -> {

                AdminPaymentHistoryResponse dto =
                        new AdminPaymentHistoryResponse();

                dto.setPaymentId(payment.getPaymentId());
                dto.setBookingId(payment.getBookingId());
                dto.setRazorpayOrderId(payment.getRazorpayOrderId());
                dto.setRazorpayPaymentId(payment.getRazorpayPaymentId());
                dto.setAmount(payment.getAmount());
                dto.setCurrency(payment.getCurrency());
                dto.setPaymentStatus(payment.getPaymentStatus());
                dto.setPaymentType(payment.getPaymentType());
                dto.setPaymentDate(payment.getCreatedAt());

                return dto;

            }).toList();

    response.setPayments(payments);

    
    return response;
}
}