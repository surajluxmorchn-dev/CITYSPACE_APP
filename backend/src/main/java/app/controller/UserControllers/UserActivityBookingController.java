package app.controller.UserControllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.ActivityBookingRequest;
import app.dto.ActivityBookingUserResponse;
import app.dto.ActivityBookingVendorResponse;
import app.service.ActivityBookingService;

@RestController
@RequestMapping("/api/activity-bookings")
@CrossOrigin(origins = "http://localhost:5173")
public class UserActivityBookingController {

    private final ActivityBookingService bookingService;

    public UserActivityBookingController(ActivityBookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Create Activity Booking
    @PostMapping
    public ResponseEntity<ActivityBookingVendorResponse> createBooking(
            @RequestBody ActivityBookingRequest request) {

        ActivityBookingVendorResponse response =
                bookingService.createBooking(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get Booking By ID
    @GetMapping("/{bookingId}")
    public ResponseEntity<ActivityBookingUserResponse> getBookingById(
            @PathVariable String bookingId) {

        return ResponseEntity.ok(
                bookingService.getBookingById(bookingId)
        );
    }

    // Get Bookings By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ActivityBookingUserResponse>> getBookingsByUserId(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                bookingService.getBookingsByUserId(userId)
        );
    }

    // Cancel Activity Booking
    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<Map<String, String>> cancelBooking(
            @PathVariable String bookingId) {

        bookingService.cancelBooking(bookingId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Activity booking cancelled successfully");
        response.put("bookingId", bookingId);
        response.put("bookingStatus", "CANCELLED");

        return ResponseEntity.ok(response);
    }
}