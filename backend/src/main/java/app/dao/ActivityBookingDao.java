
package app.dao;

import java.util.List;
import java.util.Optional;

import app.dto.ActivityBookingUserResponse;
import app.entity.Booking;

public interface ActivityBookingDao {

    List<ActivityBookingUserResponse> getAllBookings();

    List<ActivityBookingUserResponse> getBookingsByActivityId(
            String activityId);

    List<ActivityBookingUserResponse> getBookingsByVendorId(
            String vendorId);

    int save(Booking booking);
    int cancelBooking(String bookingId);

    Optional<Booking> findByBookingId(String bookingId);

    List<Booking> findByUserId(String userId);
}
