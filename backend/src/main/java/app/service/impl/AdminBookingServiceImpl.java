package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import app.dao.AdminBookingDao;
import app.dto.AdminBookingComparisonResponse;
import app.dto.AdminBookingDashboardResponse;
import app.dto.AdminBookingDetailResponse;
import app.dto.AdminBookingDetailsResponse;
import app.dto.AdminBookingFilterRequest;
import app.dto.AdminBookingPageResponse;
import app.dto.AdminBookingSummaryResponse;
import app.dto.AdminCancelledBookingPageResponse;
import app.dto.AdminCancelledBookingSummaryResponse;
import app.dto.AdminConfirmedBookingPageResponse;
import app.dto.AdminConfirmedBookingSummaryResponse;
import app.dto.AdminPendingBookingPageResponse;
import app.dto.AdminPendingBookingSummaryResponse;
import app.service.AdminBookingService;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class AdminBookingServiceImpl implements AdminBookingService {

    private final AdminBookingDao bookingDao;

    public AdminBookingServiceImpl(AdminBookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    @Override
    public AdminBookingPageResponse getAllBookings(AdminBookingFilterRequest request) {
        AdminBookingSummaryResponse summary = bookingDao.getSummary(request);
        long total = summary.getTotal();

        AdminBookingPageResponse response = new AdminBookingPageResponse();
        response.setItems(bookingDao.findBookings(request));
        response.setSummary(summary);
        response.setPage(request.getPage());
        response.setSize(request.getSize());
        response.setTotalElements(total);
        response.setTotalPages(totalPages(total, request.getSize()));
        return response;
    }

    @Override
    public AdminPendingBookingPageResponse getPendingBookings(
            AdminBookingFilterRequest request) {

        AdminPendingBookingSummaryResponse summary = bookingDao.getPendingSummary(request);
        long total = summary.getPending();

        AdminPendingBookingPageResponse response = new AdminPendingBookingPageResponse();
        response.setItems(bookingDao.findPendingBookings(request));
        response.setSummary(summary);
        response.setPage(request.getPage());
        response.setSize(request.getSize());
        response.setTotalElements(total);
        response.setTotalPages(totalPages(total, request.getSize()));
        return response;
    }

    @Override
    public AdminConfirmedBookingPageResponse getConfirmedBookings(
            AdminBookingFilterRequest request) {

        AdminConfirmedBookingSummaryResponse summary =
                bookingDao.getConfirmedSummary(request);
        long total = summary.getConfirmed();

        AdminConfirmedBookingPageResponse response =
                new AdminConfirmedBookingPageResponse();
        response.setItems(bookingDao.findConfirmedBookings(request));
        response.setSummary(summary);
        response.setPage(request.getPage());
        response.setSize(request.getSize());
        response.setTotalElements(total);
        response.setTotalPages(totalPages(total, request.getSize()));
        return response;
    }

    @Override
    public AdminCancelledBookingPageResponse getCancelledBookings(
            AdminBookingFilterRequest request) {

        AdminCancelledBookingSummaryResponse summary =
                bookingDao.getCancelledSummary(request);
        long total = summary.getCancelled();

        AdminCancelledBookingPageResponse response =
                new AdminCancelledBookingPageResponse();
        response.setItems(bookingDao.findCancelledBookings(request));
        response.setSummary(summary);
        response.setPage(request.getPage());
        response.setSize(request.getSize());
        response.setTotalElements(total);
        response.setTotalPages(totalPages(total, request.getSize()));
        return response;
    }

    @Override
    public AdminBookingDetailsResponse getBookingDetails(String bookingId) {
        AdminBookingDetailResponse booking = bookingDao.findBookingById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        AdminBookingDetailsResponse response = new AdminBookingDetailsResponse();
        response.setBooking(booking);
        response.setPayments(bookingDao.findPaymentsByBookingId(bookingId));
        return response;
    }

    @Override
    public AdminBookingDashboardResponse getDashboardSummary(
            AdminBookingFilterRequest request) {

        LocalDate start = request.getStartDate();
        LocalDate end = request.getEndDate();

        AdminBookingFilterRequest currentFilter = dateFilter(start, end);

        AdminConfirmedBookingSummaryResponse confirmed =
                bookingDao.getConfirmedSummary(currentFilter);

        AdminCancelledBookingSummaryResponse cancelled =
                bookingDao.getCancelledSummary(currentFilter);

        AdminBookingDashboardResponse response = new AdminBookingDashboardResponse();
        response.setAll(bookingDao.getSummary(currentFilter));
        response.setPending(bookingDao.getPendingSummary(currentFilter));
        response.setConfirmed(confirmed);
        response.setCancelled(cancelled);
        response.setCancellationRatePercent(cancelled.getCancellationRatePercent());

        if (start != null && end != null) {
            response.setComparison(comparePreviousPeriod(start, end, confirmed));
        }
        return response;
    }

    private AdminBookingFilterRequest dateFilter(LocalDate start, LocalDate end) {
        AdminBookingFilterRequest filter = new AdminBookingFilterRequest();
        filter.setStartDate(start);
        filter.setEndDate(end);
        return filter;
    }

    private AdminBookingComparisonResponse comparePreviousPeriod(
            LocalDate start, LocalDate end, AdminConfirmedBookingSummaryResponse confirmed) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;

        AdminBookingFilterRequest previousFilter = dateFilter(start.minusDays(days), start.minusDays(1));

        AdminConfirmedBookingSummaryResponse previous =
                bookingDao.getConfirmedSummary(previousFilter);

        AdminBookingComparisonResponse comparison =
                new AdminBookingComparisonResponse();

        comparison.setPreviousStartDate(previousFilter.getStartDate());
        comparison.setPreviousEndDate(previousFilter.getEndDate());

        comparison.setConfirmedChangePercent(percentageChange(
                BigDecimal.valueOf(confirmed.getConfirmed()),
                BigDecimal.valueOf(previous.getConfirmed())));

        comparison.setTotalBookingsChangePercent(percentageChange(
                BigDecimal.valueOf(confirmed.getTotal()),
                BigDecimal.valueOf(previous.getTotal())));

        comparison.setRevenueChangePercent(percentageChange(
                confirmed.getTotalRevenue(), previous.getTotalRevenue()));
        return comparison;
    }

    private long totalPages(long total, int size) {
        long pages = total / size;
        if (total % size != 0) {
            pages++;
        }
        return pages;
    }

    private BigDecimal percentageChange(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return null;
        }

        return current.subtract(previous)
                .movePointRight(2)
                .divide(previous, 2, RoundingMode.HALF_UP);
    }
}