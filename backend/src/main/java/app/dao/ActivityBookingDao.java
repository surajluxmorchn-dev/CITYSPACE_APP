
package app.dao;

import java.util.List;
import java.util.Optional;

import app.dto.ActivityBookingVendorResponse;
import app.entity.Booking;

public interface ActivityBookingDao {

    List<ActivityBookingVendorResponse> getAllBookings();

    List<ActivityBookingVendorResponse> getBookingsByActivityId(
            String activityId);

    List<ActivityBookingVendorResponse> getBookingsByVendorId(
            String vendorId);

    int save(Booking booking);
    int cancelBooking(String bookingId);

    Optional<Booking> findByBookingId(String bookingId);

    List<Booking> findByUserId(String userId);
}
