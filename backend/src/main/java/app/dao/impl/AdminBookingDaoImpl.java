package app.dao.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import app.dao.AdminBookingDao;
import app.dto.AdminBookingDetailResponse;
import app.dto.AdminBookingFilterRequest;
import app.dto.AdminBookingPaymentResponse;
import app.dto.AdminBookingRowResponse;
import app.dto.AdminBookingSummaryResponse;
import app.dto.AdminCancelledBookingRowResponse;
import app.dto.AdminCancelledBookingSummaryResponse;
import app.dto.AdminConfirmedBookingSummaryResponse;
import app.dto.AdminPendingBookingSummaryResponse;
import app.mapper.AdminBookingRowMapper;
import app.util.BookingFilters.Direction;
import app.util.BookingFilters.Module;
import app.util.BookingFilters.SortBy;
import app.util.BookingFilters.Status;

@Repository
@PropertySource("classpath:sql.properties")
public class AdminBookingDaoImpl implements AdminBookingDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AdminBookingRowMapper bookingMapper;


    private final RowMapper<AdminCancelledBookingRowResponse> cancelledMapper =
            BeanPropertyRowMapper.newInstance(AdminCancelledBookingRowResponse.class);

    private final RowMapper<AdminBookingDetailResponse> detailMapper =
            BeanPropertyRowMapper.newInstance(AdminBookingDetailResponse.class);

    private final RowMapper<AdminBookingPaymentResponse> paymentMapper =
            BeanPropertyRowMapper.newInstance(AdminBookingPaymentResponse.class);

    @Value("${admin.booking.list}")
    private String listSql;

    @Value("${admin.booking.summary}")
    private String summarySql;

    @Value("${admin.booking.pending.list}")
    private String pendingListSql;

    @Value("${admin.booking.pending.summary}")
    private String pendingSummarySql;

    @Value("${admin.booking.confirmed.summary}")
    private String confirmedSummarySql;

    @Value("${admin.cancelled.list}")
    private String cancelledListSql;

    @Value("${admin.cancelled.summary}")
    private String cancelledSummarySql;

    @Value("${admin.booking.details.header}")
    private String detailSql;

    @Value("${admin.booking.details.payments}")
    private String paymentSql;

    @Override
    public List<AdminBookingRowResponse> findBookings(
            AdminBookingFilterRequest request) {

        return findPage(listSql, request, request.getStatus(), bookingMapper);
    }

    @Override
    public List<AdminBookingRowResponse> findPendingBookings(
            AdminBookingFilterRequest request) {

        return findPage(pendingListSql, request, Status.PENDING, (rs, rowNum) -> {
            AdminBookingRowResponse booking = bookingMapper.mapRow(rs, rowNum);
            booking.setPendingReason(rs.getString("pending_reason"));
            return booking;
        });
    }

    @Override
    public List<AdminBookingRowResponse> findConfirmedBookings(
            AdminBookingFilterRequest request) {

        return findPage(listSql, request, Status.CONFIRMED, bookingMapper);
    }

    @Override
    public List<AdminCancelledBookingRowResponse> findCancelledBookings(
            AdminBookingFilterRequest request) {

        return findPage(cancelledListSql, request, Status.CANCELLED, cancelledMapper);
    }

    private <T> List<T> findPage(
            String baseSql,
            AdminBookingFilterRequest request,
            Status status,
            RowMapper<T> mapper) {

        StringBuilder sql = new StringBuilder(baseSql);
        List<Object> parameters = new ArrayList<>();

        appendFilters(sql, parameters, request, status);

        String column = request.getSortBy() == SortBy.amount
                ? "amount"
                : "b.booking_date";

        String direction = request.getSortDirection() == Direction.ASC
                ? "ASC"
                : "DESC";

        sql.append(" ORDER BY ")
                .append(column)
                .append(" ")
                .append(direction)
                .append(", b.booking_id ASC LIMIT ? OFFSET ?");

        parameters.add(request.getSize());
        parameters.add((long) request.getPage() * request.getSize());

        return jdbcTemplate.query(sql.toString(), mapper, parameters.toArray());
    }

    @Override
    public AdminBookingSummaryResponse getSummary(
            AdminBookingFilterRequest request) {

        return querySummary(summarySql, request, request.getStatus(), (rs, rowNum) -> {
            AdminBookingSummaryResponse summary = new AdminBookingSummaryResponse();
            summary.setEvents(rs.getLong("events"));
            summary.setTickets(rs.getLong("tickets"));
            summary.setVendor(rs.getLong("vendor"));
            summary.setService(rs.getLong("service"));
            summary.setTotal(rs.getLong("total"));
            return summary;
        });
    }

    @Override
    public AdminPendingBookingSummaryResponse getPendingSummary(
            AdminBookingFilterRequest request) {

        return querySummary(pendingSummarySql, request, Status.ALL, (rs, rowNum) -> {
            AdminPendingBookingSummaryResponse summary =
                    new AdminPendingBookingSummaryResponse();

            summary.setPending(rs.getLong("pending"));
            summary.setConfirmed(rs.getLong("confirmed"));
            summary.setCancelled(rs.getLong("cancelled"));
            summary.setCompleted(rs.getLong("completed"));
            summary.setTotal(rs.getLong("total"));
            return summary;
        });
    }

    @Override
    public AdminConfirmedBookingSummaryResponse getConfirmedSummary(
            AdminBookingFilterRequest request) {

        return querySummary(confirmedSummarySql, request, Status.ALL, (rs, rowNum) -> {
            AdminConfirmedBookingSummaryResponse summary =
                    new AdminConfirmedBookingSummaryResponse();

            summary.setConfirmed(rs.getLong("confirmed_count"));
            summary.setActiveReservations(rs.getLong("active_reservations"));
            summary.setTotal(rs.getLong("total_bookings"));
            summary.setTotalRevenue(rs.getBigDecimal("total_revenue"));
            return summary;
        });
    }

    @Override
    public AdminCancelledBookingSummaryResponse getCancelledSummary(
            AdminBookingFilterRequest request) {

        return querySummary(cancelledSummarySql, request, Status.ALL, (rs, rowNum) -> {
            long total = rs.getLong("total_bookings");
            long cancelled = rs.getLong("cancelled");

            BigDecimal rate = BigDecimal.ZERO.setScale(2);
            if (total > 0) {
                rate = BigDecimal.valueOf(cancelled)
                        .movePointRight(2)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            }

            AdminCancelledBookingSummaryResponse summary =
                    new AdminCancelledBookingSummaryResponse();

            summary.setCancelled(cancelled);
            summary.setTotal(total);
            summary.setTotalCancelledRevenue(rs.getBigDecimal("cancelled_revenue"));
            summary.setTotalRefundAmount(rs.getBigDecimal("total_refund_amount"));
            summary.setCancellationRatePercent(rate);
            return summary;
        });
    }

    private <T> T querySummary(
            String baseSql,
            AdminBookingFilterRequest request,
            Status status,
            RowMapper<T> mapper) {

        StringBuilder sql = new StringBuilder(baseSql);
        List<Object> parameters = new ArrayList<>();

        appendFilters(sql, parameters, request, status);

        return jdbcTemplate.queryForObject(
                sql.toString(), mapper, parameters.toArray());
    }

    @Override
    public Optional<AdminBookingDetailResponse> findBookingById(String bookingId) {
        return jdbcTemplate.query(detailSql, detailMapper, bookingId)
                .stream()
                .findFirst();
    }

    @Override
    public List<AdminBookingPaymentResponse> findPaymentsByBookingId(String bookingId) {
        return jdbcTemplate.query(paymentSql, paymentMapper, bookingId);
    }

    private void appendFilters(
            StringBuilder sql,
            List<Object> parameters,
            AdminBookingFilterRequest request,
            Status status) {

        List<String> conditions = new ArrayList<>();

        if (request.getModule() != null && request.getModule() != Module.ALL) {
            conditions.add("c.category_name = ?");
            parameters.add(request.getModule().name());
        }

        if (status != null && status != Status.ALL) {
            conditions.add("b.booking_status = ?");
            parameters.add(status.name());
        }

        if (request.getStartDate() != null) {
            conditions.add("b.booking_date >= ?");
            parameters.add(request.getStartDate().atStartOfDay());
        }

        if (request.getEndDate() != null) {
            conditions.add("b.booking_date < ?");
            parameters.add(request.getEndDate().plusDays(1).atStartOfDay());
        }

        String search = request.getSearch();
        if (search != null && !search.isBlank()) {
            String escaped = search.strip()
                    .toLowerCase(Locale.ROOT)
                    .replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_");

            String pattern = "%" + escaped + "%";

            conditions.add(
                    "(LOWER(b.booking_id) LIKE ? ESCAPE '!'"
                    + " OR LOWER(u.user_name) LIKE ? ESCAPE '!'"
                    + " OR LOWER(e.event_name) LIKE ? ESCAPE '!')");

            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
    }
}