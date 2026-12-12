
package app.controller.VendorControllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivityBookingRequest;

import app.dto.ActivityBookingVendorResponse;
import app.service.ActivityBookingService;

@RestController
@RequestMapping("/api/activities/bookings")
public class VendorActivityBookingController {

    private final ActivityBookingService activityBookingService;

    public VendorActivityBookingController(
            ActivityBookingService activityBookingService) {

        this.activityBookingService = activityBookingService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityBookingVendorResponse>> getAllBookings() {

        return ResponseEntity.ok(
                activityBookingService.getAllBookings()
        );
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<ActivityBookingVendorResponse>> getBookingsByVendor(
            @PathVariable String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required.");
        }

        return ResponseEntity.ok(
                activityBookingService.getBookingsByVendorId(vendorId)
        );
    }

    @PostMapping("/search")
    public ResponseEntity<List<ActivityBookingVendorResponse>> searchBookings(
            @RequestBody ActivityBookingRequest request) {

        if (request.getActivityId() == null
                || request.getActivityId().isBlank()) {

            throw new IllegalArgumentException(
                    "Activity ID is required."
            );
        }

        return ResponseEntity.ok(
                activityBookingService.getBookingsByActivityId(
                        request.getActivityId()
                )
        );
    }
}
