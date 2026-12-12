
package app.dao.impl;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.PlayVenueProfileDao;
import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;
import app.mapper.PlayVenueProfileMapper;

@Repository
public class PlayVenueProfileDaoImpl implements PlayVenueProfileDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayVenueProfileMapper mapper;

    public PlayVenueProfileDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayVenueProfileMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public PlayVenueProfileResponse getProfile(String vendorId) {
        List<PlayVenueProfileResponse> rows = jdbcTemplate.query(
                "SELECT vendor_id, play_name AS venue_name, " +
                "play_category AS sport, " +
                "indoor_outdoor_type AS venue_type, " +
                "phone, " +
                "COALESCE(NULLIF(TRIM(street_address), ''), " +
                "NULLIF(TRIM(CONCAT_WS(', ', NULLIF(area, ''), NULLIF(city, ''), " +
                "NULLIF(state, ''), NULLIF(pin_code, ''))), '')) AS address, " +
                "latitude, longitude, " +
                "play_description AS description " +
                "FROM vendor_play_details " +
                "WHERE vendor_id = ?",
                mapper,
                vendorId
        );

        if (rows.isEmpty()) {
            PlayVenueProfileResponse empty = new PlayVenueProfileResponse();
            empty.setVendorId(vendorId);
            return empty;
        }
        return rows.get(0);
    }

    @Override
    @Transactional
    public int updateProfile(PlayVenueProfileRequest request) {
        String address = request.getAddress() != null ? request.getAddress().trim() : null;
        String area = null;
        String city = null;
        if (address != null && !address.isEmpty()) {
            String[] parts = address.split(",");
            if (parts.length >= 2) {
                city = parts[parts.length - 1].trim();
                area = parts[parts.length - 2].trim();
                if (city.matches("\\d{5,6}") && parts.length >= 3) {
                    city = parts[parts.length - 2].trim();
                    area = parts[parts.length - 3].trim();
                }
            } else {
                city = address;
            }
        }

        return jdbcTemplate.update(
                "INSERT INTO vendor_play_details " +
                "(vendor_id, play_name, play_category, indoor_outdoor_type, phone, " +
                "street_address, area, city, latitude, longitude, play_description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "play_name = VALUES(play_name), " +
                "play_category = VALUES(play_category), " +
                "indoor_outdoor_type = VALUES(indoor_outdoor_type), " +
                "phone = VALUES(phone), " +
                "street_address = VALUES(street_address), " +
                "area = VALUES(area), " +
                "city = VALUES(city), " +
                "latitude = VALUES(latitude), " +
                "longitude = VALUES(longitude), " +
                "play_description = VALUES(play_description)",
                request.getVendorId(),
                request.getVenueName(),
                request.getSport(),
                request.getVenueType(),
                request.getPhone(),
                address,
                area,
                city,
                request.getLatitude(),
                request.getLongitude(),
                request.getDescription()
        );
    }
}
