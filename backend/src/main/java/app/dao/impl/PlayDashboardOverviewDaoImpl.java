
package app.dao.impl;

import app.dao.PlayDashboardOverviewDao;
import app.dto.PlayDashboardOverviewRequest;
import app.dto.PlayDashboardOverviewResponse;
import app.dto.PlayVisitorsByDayDTO;
import app.mapper.PlayDashboardOverviewMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PlayDashboardOverviewDaoImpl
        implements PlayDashboardOverviewDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayDashboardOverviewMapper mapper;

    public PlayDashboardOverviewDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayDashboardOverviewMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public PlayDashboardOverviewResponse getOverview(
            PlayDashboardOverviewRequest request) {

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT capacity, minimum_age, maximum_age, indoor_outdoor_type " +
                "FROM vendor_play_details WHERE vendor_id = ?",
                request.getVendorId()
        );

        Map<String, Object> venue = rows.isEmpty() ? null : rows.get(0);

        String suitableAges = null;
        if (venue != null) {
            Object minAge = venue.get("minimum_age");
            Object maxAge = venue.get("maximum_age");
            if (minAge != null && maxAge != null) {
                suitableAges = minAge + "-" + maxAge;
            } else if (minAge != null) {
                suitableAges = String.valueOf(minAge);
            } else if (maxAge != null) {
                suitableAges = String.valueOf(maxAge);
            }
        }

        String venueType = venue != null && venue.get("indoor_outdoor_type") != null
                ? venue.get("indoor_outdoor_type").toString()
                : null;

        Integer capacity = venue != null && venue.get("capacity") != null
                ? ((Number) venue.get("capacity")).intValue()
                : 0;

        Integer bookings = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM play_bookings " +
                "WHERE vendor_id = ? AND DATE(booking_date) = ?",
                Integer.class,
                request.getVendorId(),
                request.getDate()
        );

        List<PlayVisitorsByDayDTO> visitors = new ArrayList<>();

        return mapper.mapResponse(
                bookings != null ? bookings : 0,
                capacity,
                suitableAges,
                venueType,
                visitors
        );
    }
}
