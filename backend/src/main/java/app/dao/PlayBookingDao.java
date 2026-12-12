
package app.dao;

import java.util.List;
import java.util.Optional;

import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;
import app.dto.PlayBookingRequest;
import app.dto.PlayBookingResponse;
public interface PlayBookingDao {

    List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request);
     int createBooking(String bookingId, PlayBookingRequest request);

    Optional<PlayBookingResponse> findByBookingId(String bookingId);

    List<PlayBookingResponse> findByUserId(String userId);

    int cancelBooking(String bookingId);

    int updateBookingStatus(String bookingId, String status);
}
