package app.service;

import app.dto.AdminBookingDashboardResponse;
import app.dto.AdminBookingDetailsResponse;
import app.dto.AdminBookingFilterRequest;
import app.dto.AdminBookingPageResponse;
import app.dto.AdminCancelledBookingPageResponse;
import app.dto.AdminConfirmedBookingPageResponse;
import app.dto.AdminPendingBookingPageResponse;

public interface AdminBookingService {

    AdminBookingPageResponse getAllBookings(AdminBookingFilterRequest request);

    AdminPendingBookingPageResponse getPendingBookings(AdminBookingFilterRequest request);

    AdminConfirmedBookingPageResponse getConfirmedBookings(AdminBookingFilterRequest request);

    AdminCancelledBookingPageResponse getCancelledBookings(AdminBookingFilterRequest request);

    AdminBookingDashboardResponse getDashboardSummary(AdminBookingFilterRequest request);

    AdminBookingDetailsResponse getBookingDetails(String bookingId);
}