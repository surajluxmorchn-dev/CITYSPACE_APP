package app.dao;

import java.util.List;
import java.util.Optional;

import app.dto.AdminBookingDetailResponse;
import app.dto.AdminBookingFilterRequest;
import app.dto.AdminBookingPaymentResponse;
import app.dto.AdminBookingRowResponse;
import app.dto.AdminBookingSummaryResponse;
import app.dto.AdminCancelledBookingRowResponse;
import app.dto.AdminCancelledBookingSummaryResponse;
import app.dto.AdminConfirmedBookingSummaryResponse;
import app.dto.AdminPendingBookingSummaryResponse;

public interface AdminBookingDao {

    List<AdminBookingRowResponse> findBookings(
            AdminBookingFilterRequest request);

    AdminBookingSummaryResponse getSummary(
            AdminBookingFilterRequest request);

    List<AdminBookingRowResponse> findPendingBookings(
            AdminBookingFilterRequest request);

    AdminPendingBookingSummaryResponse getPendingSummary(
            AdminBookingFilterRequest request);

    List<AdminBookingRowResponse> findConfirmedBookings(
            AdminBookingFilterRequest request);

    AdminConfirmedBookingSummaryResponse getConfirmedSummary(
            AdminBookingFilterRequest request);

    List<AdminCancelledBookingRowResponse> findCancelledBookings(
            AdminBookingFilterRequest request);

    AdminCancelledBookingSummaryResponse getCancelledSummary(
            AdminBookingFilterRequest request);

    Optional<AdminBookingDetailResponse> findBookingById(String bookingId);

    List<AdminBookingPaymentResponse> findPaymentsByBookingId(String bookingId);
}