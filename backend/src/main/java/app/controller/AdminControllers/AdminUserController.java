package app.controller.AdminControllers;

import java.time.LocalDate;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.AdminUserBookingResponse;
import app.dto.AdminUserListResponse;
import app.dto.AdminUserPaymentHistoryResponse;
import app.dto.AdminUserResponse;
import app.dto.AdminUserStatusRequest;
import app.dto.BookingSummaryResponse;
import app.service.impl.AdminUserServiceImpl;
import app.util.UserStatus;


@RestController
@RequestMapping("api/admin")
public class AdminUserController {
  
	@Autowired 
	private AdminUserServiceImpl adminService;
	
	@GetMapping("/getallusers")
	public ResponseEntity<?> getAllUsers(

	        @RequestParam(required = false) String search,
	        
	        @RequestParam(required = false) String status,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate fromDate,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate toDate) {

	  AdminUserListResponse response =
	            adminService.getAllUsers(
	                    search,status, fromDate, toDate);

	    return new ResponseEntity<>(response, HttpStatus.OK);
	}
	
	@GetMapping("/user/{userId}")
	public ResponseEntity<AdminUserResponse> getUserDetails(
	        @PathVariable String userId) {

	    AdminUserResponse response =
	            adminService.getUserDetails(userId);

	    return ResponseEntity.ok(response);
	}
	
	@PutMapping("/user/{userId}/status")
	public ResponseEntity<?> updateUserStatus(
	        @PathVariable String userId,
	        @RequestBody AdminUserStatusRequest request) {
		
		System.out.println("Service action: " + request.getAction());

	    UserStatus userStatus = UserStatus.fromAction(request.getAction());

	    String message = adminService.updateUserStatus(
	            userId,
	            request.getAction()
	    );

	    return new ResponseEntity<>(message,HttpStatus.OK);
	}
	
	@DeleteMapping("/user/{userId}")
	public ResponseEntity<?> deleteUser(
	        @PathVariable String userId) {

	    String message = adminService.deleteUser(userId);
	    System.out.println(message);

	    return new ResponseEntity<>(message,HttpStatus.OK);
	}
	
	@GetMapping("/user/{userId}/booking-summary")
	public ResponseEntity<AdminUserBookingResponse> getUserBookingSummary(

	        @PathVariable String userId,

	        @RequestParam(required = false) String search,

	        @RequestParam(required = false) String category,

	        @RequestParam(required = false) String bookingStatus,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate fromDate,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate toDate) {

	    AdminUserBookingResponse response =
	            adminService.getUserBookingHistory(
	                    userId,
	                    search,
	                    category,
	                    bookingStatus,
	                    fromDate,
	                    toDate
	            );

	    return ResponseEntity.ok(response);
	}
	
	@GetMapping("/user/{userId}/payments")
	public ResponseEntity<AdminUserPaymentHistoryResponse> getUserPaymentHistory(

	        @PathVariable String userId,

	        @RequestParam(required = false) String search,

	        @RequestParam(required = false) String paymentType,

	        @RequestParam(required = false) String paymentStatus,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate fromDate,

	        @RequestParam(required = false)
	        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	        LocalDate toDate,

	        @RequestParam(defaultValue = "0") int page,

	        @RequestParam(defaultValue = "10") int size) {

	    AdminUserPaymentHistoryResponse response =
	            adminService.getUserPaymentHistory(
	                    userId,
	                    search,
	                    paymentType,
	                    paymentStatus,
	                    fromDate,
	                    toDate
	                   
	            );

	    return ResponseEntity.ok(response);
	}
	
	
	
}
