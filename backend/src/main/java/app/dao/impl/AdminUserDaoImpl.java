package app.dao.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminUserDao;
import app.dto.BookingSummaryResponse;
import app.entity.Booking;
import app.entity.Event;
import app.entity.Payment;
import app.entity.User;
import app.entity.Vendor;
import app.mapper.BookingRowMapper;
import app.mapper.PaymentRowMapper;
import app.mapper.UserRowMapper;

@Repository
public class AdminUserDaoImpl implements AdminUserDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRowMapper userRowMapper;
    
    @Autowired
    private BookingRowMapper bookingRowMapper;
    
    @Autowired
    private PaymentRowMapper paymentRowMapper;

    @Value("${admin.getAllUsers}")
    private String getAllUsersQuery;
    
    @Value("${admin.totalUsers}")
    private String totalUsersQuery;

    @Value("${admin.activeMembers}")
    private String activeMembersQuery;

    @Value("${admin.inactiveMembers}")
    private String inactiveMembersQuery;
    
    @Value("${admin.getUserDetails}")
    private String getUserDetailsQuery;
    
    @Value("${admin.getUserBookingCount}")
    private String getUserBookingCountQuery;
    
    @Value("${admin.getUserPaymentCount}")
    private String getUserPaymentCountQuery;
    
    @Value("${admin.updateUserStatus}")
    private String updateUserStatusQuery;
    
    
    @Value("${admin.deleteUser}")
    private String deleteUserQuery;
    
    @Value("${admin.getUserBookingSummary}")
    private String getUserBookingSummaryQuery;
    
    @Value("${admin.getUserBookingHistory}")
    private String getUserBookingHistoryQuery;
    
    @Value("${admin.getVendorDetails}")
    private String getVendorDetailsQuery;
    
    @Value("${admin.getEventDetails}")
    private String getEventDetailsQuery;
    
    @Value("${admin.getUserPaymentHistory}")
    private String getUserPaymentHistoryQuery;
    
    @Value("${admin.getFilteredPaymentCount}")
    private String getFilteredPaymentCountQuery;

    @Value("${admin.getTotalTransactions}")
    private String getTotalTransactionsQuery;

    @Value("${admin.getSuccessfulPayments}")
    private String getSuccessfulPaymentsQuery;

    @Value("${admin.getPendingPayments}")
    private String getPendingPaymentsQuery;

    @Value("${admin.getFailedPayments}")
    private String getFailedPaymentsQuery;

@Override
public List<User> getAllUsers(
        String search,
        String status,
        LocalDate fromDate,
        LocalDate toDate) {

    LocalDateTime fromDateTime =
            fromDate != null ? fromDate.atStartOfDay() : null;

    LocalDateTime toDateTime =
            toDate != null ? toDate.plusDays(1).atStartOfDay() : null;

    return jdbcTemplate.query(
            getAllUsersQuery,
            userRowMapper,
            search, search, search, search, search, search,
            status, status, status,
            fromDateTime, fromDateTime,
            toDateTime, toDateTime
    );
}

    
    
    public Long getTotalUsers() {
        return jdbcTemplate.queryForObject(
            totalUsersQuery, Long.class
        );
    }

    public Long getActiveMembers() {
        return jdbcTemplate.queryForObject(
            activeMembersQuery, Long.class
        );
    }

    public Long getInactiveMembers() {
        return jdbcTemplate.queryForObject(
            inactiveMembersQuery, Long.class
        );
    }

    @Override
    public User getUserDetails(String userId) {

        List<User> users = jdbcTemplate.query(
                getUserDetailsQuery,
                userRowMapper,
                userId
        );

        if (users.isEmpty()) {
            return null;
        }

        return users.get(0);
    }
    
    @Override
    public int updateUserStatus(String userId, String status) {

        return jdbcTemplate.update(
                updateUserStatusQuery,
                status,
                userId
        );
    }
    
    @Override
    public Long getUserBookingCount(String userId) {

        return jdbcTemplate.queryForObject(
                getUserBookingCountQuery,
                Long.class,
                userId
        );
    }

    public Long getUserPaymentCount(String userId) {
        return jdbcTemplate.queryForObject(
                getUserPaymentCountQuery,
                Long.class,
                userId
        );
    }
    @Override
    public int deleteUser(String userId) {

        return jdbcTemplate.update(
                deleteUserQuery,
                userId
        );
    }
    
    @Override
    public BookingSummaryResponse getUserBookingSummary(String userId) {

        return jdbcTemplate.queryForObject(
                getUserBookingSummaryQuery,
                (rs, rowNum) -> {

                    BookingSummaryResponse response =
                            new BookingSummaryResponse();

                    response.setTotalBookings(
                            rs.getLong("total_bookings"));

                    response.setCompletedBookings(
                            rs.getLong("completed_bookings"));

                    response.setPendingBookings(
                            rs.getLong("pending_bookings"));

                    response.setCancelledBookings(
                            rs.getLong("cancelled_bookings"));

                    return response;
                },
                userId
        );
    }
    
    @Override
    public List<Booking> getUserBookingHistory(
            String userId,
            String search,
            String category,
            String bookingStatus,
            LocalDate fromDate,
            LocalDate toDate) {

        LocalDateTime fromDateTime =
                fromDate != null ? fromDate.atStartOfDay() : null;

        LocalDateTime toDateTime =
                toDate != null ? toDate.plusDays(1).atStartOfDay() : null;

        return jdbcTemplate.query(
                getUserBookingHistoryQuery,
                bookingRowMapper,
                userId,

                search, search, search, search,
                search, search, search,

                category, category, category,

                bookingStatus, bookingStatus, bookingStatus,

                fromDateTime, fromDateTime,
                toDateTime, toDateTime
        );
    }
    
    @Override
    public Vendor getVendorDetails(String vendorId) {

        List<Vendor> vendors = jdbcTemplate.query(
                getVendorDetailsQuery,
                (rs, rowNum) -> {

                    Vendor vendor = new Vendor();

                    vendor.setVendorId(rs.getString("vendor_id"));
                    vendor.setFirstName(rs.getString("first_name"));
                    vendor.setLastName(rs.getString("last_name"));
                    vendor.setVendorName(rs.getString("vendor_name"));
                    vendor.setVendorEmail(rs.getString("vendor_email"));
                    vendor.setStatus(rs.getString("status"));

                    return vendor;
                },
                vendorId
        );

        return vendors.isEmpty() ? null : vendors.get(0);
    }
    
    @Override
    public Event getEventDetails(String eventId) {

        List<Event> events = jdbcTemplate.query(
                getEventDetailsQuery,
                (rs, rowNum) -> {

                    Event event = new Event();

                    event.setId(rs.getString("id"));
                    event.setCategoryName(rs.getString("category_name"));

                    return event;
                },
                eventId
        );

        return events.isEmpty() ? null : events.get(0);
    }
    
    @Override
    public List<Payment> getUserPaymentHistory(
            String userId,
            String search,
            String paymentType,
            String paymentStatus,
            LocalDateTime fromDate,
            LocalDateTime toDate
            ) {

        return jdbcTemplate.query(
                getUserPaymentHistoryQuery,
                paymentRowMapper,
                userId,
                search, search, search, search,
                paymentType, paymentType,
                paymentStatus, paymentStatus,
                fromDate, fromDate,
                toDate, toDate
               
        );
    }

    @Override
    public Long getFilteredPaymentCount(
            String userId,
            String search,
            String paymentType,
            String paymentStatus,
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        return jdbcTemplate.queryForObject(
                getFilteredPaymentCountQuery,
                Long.class,
                userId,
                search, search, search, search,
                paymentType, paymentType,
                paymentStatus, paymentStatus,
                fromDate, fromDate,
                toDate, toDate
        );
    }

    @Override
    public Long getTotalTransactions(String userId) {
        return jdbcTemplate.queryForObject(
                getTotalTransactionsQuery, Long.class, userId);
    }

    @Override
    public Long getSuccessfulPayments(String userId) {
        return jdbcTemplate.queryForObject(
                getSuccessfulPaymentsQuery, Long.class, userId);
    }

    @Override
    public Long getPendingPayments(String userId) {
        return jdbcTemplate.queryForObject(
                getPendingPaymentsQuery, Long.class, userId);
    }

    @Override
    public Long getFailedPayments(String userId) {
        return jdbcTemplate.queryForObject(
                getFailedPaymentsQuery, Long.class, userId);
    }
    
    

}

