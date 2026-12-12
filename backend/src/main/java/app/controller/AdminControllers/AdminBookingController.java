package app.controller.AdminControllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.AdminBookingDashboardResponse;
import app.dto.AdminBookingDetailsResponse;
import app.dto.AdminBookingFilterRequest;
import app.dto.AdminBookingPageResponse;
import app.dto.AdminCancelledBookingPageResponse;
import app.dto.AdminConfirmedBookingPageResponse;
import app.dto.AdminPendingBookingPageResponse;
import app.service.AdminBookingService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final AdminBookingService bookingService;

    public AdminBookingController(AdminBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<AdminBookingPageResponse> getAllBookings(
            @Valid @ModelAttribute AdminBookingFilterRequest request) {

        return ResponseEntity.ok(bookingService.getAllBookings(request));
    }

    @GetMapping("/pending")
    public ResponseEntity<AdminPendingBookingPageResponse> getPendingBookings(
            @Valid @ModelAttribute AdminBookingFilterRequest request) {

        return ResponseEntity.ok(bookingService.getPendingBookings(request));
    }

    @GetMapping("/confirmed")
    public ResponseEntity<AdminConfirmedBookingPageResponse> getConfirmedBookings(
            @Valid @ModelAttribute AdminBookingFilterRequest request) {

        return ResponseEntity.ok(bookingService.getConfirmedBookings(request));
    }

    @GetMapping("/cancelled")
    public ResponseEntity<AdminCancelledBookingPageResponse> getCancelledBookings(
            @Valid @ModelAttribute AdminBookingFilterRequest request) {

        return ResponseEntity.ok(bookingService.getCancelledBookings(request));
    }

    @GetMapping("/dashboard-summary")
    public ResponseEntity<AdminBookingDashboardResponse> getDashboardSummary(
            @Valid @ModelAttribute AdminBookingFilterRequest request) {

        return ResponseEntity.ok(bookingService.getDashboardSummary(request));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<AdminBookingDetailsResponse> getBookingDetails(
            @PathVariable("bookingId") String bookingId) {

        return ResponseEntity.ok(bookingService.getBookingDetails(bookingId));
    }
}