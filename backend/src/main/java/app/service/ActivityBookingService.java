
package app.service;

import java.util.List;
import app.dto.ActivityBookingRequest;

import app.dto.ActivityBookingUserResponse;
import app.dto.ActivityBookingVendorResponse;

public interface ActivityBookingService {

    List<ActivityBookingVendorResponse> getAllBookings();

    List<ActivityBookingVendorResponse> getBookingsByActivityId(
            String activityId);

    List<ActivityBookingVendorResponse> getBookingsByVendorId(
            String vendorId);

    List<ActivityBookingUserResponse> getBookingsByUserId(String userId);
    
    ActivityBookingVendorResponse createBooking(ActivityBookingRequest request);

    ActivityBookingUserResponse getBookingById(String bookingId);

    

    void cancelBooking(String bookingId);
}
