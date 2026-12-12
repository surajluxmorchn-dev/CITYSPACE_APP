package app.dao.impl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dao.PlayAmenitiesSafetyDao;
import app.dto.PlayAmenitiesSafetyRequest;
import app.dto.PlayAmenitiesSafetyResponse;
import app.mapper.PlayAmenitiesSafetyMapper;

@Repository
public class PlayAmenitiesSafetyDaoImpl implements PlayAmenitiesSafetyDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayAmenitiesSafetyMapper mapper;
    private final ObjectMapper objectMapper;

    @Value("${play.amenities.safety.get}")
    private String getQuery;

    @Value("${play.amenities.safety.update}")
    private String updateQuery;

    public PlayAmenitiesSafetyDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayAmenitiesSafetyMapper mapper,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public PlayAmenitiesSafetyResponse getAmenitiesSafety(String vendorId) {
        List<PlayAmenitiesSafetyResponse> rows = jdbcTemplate.query(
                getQuery,
                mapper,
                vendorId
        );
        if (rows.isEmpty()) {
            PlayAmenitiesSafetyResponse empty = new PlayAmenitiesSafetyResponse();
            empty.setVendorId(vendorId);
            empty.setSafetyEquipment(Collections.emptyList());
            empty.setAmenities(Collections.emptyList());
            return empty;
        }
        return rows.get(0);
    }

    @Override
    public int updateAmenitiesSafety(PlayAmenitiesSafetyRequest request) {

        String safetyEquipmentJson;
        String amenitiesJson;

        try {
            safetyEquipmentJson = objectMapper.writeValueAsString(
                    request.getSafetyEquipment() == null
                            ? Collections.emptyList()
                            : request.getSafetyEquipment()
            );
            amenitiesJson = objectMapper.writeValueAsString(
                    request.getAmenities() == null
                            ? Collections.emptyList()
                            : request.getAmenities()
            );
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Unable to convert safety equipment or amenities to JSON", e);
        }

        int updated = jdbcTemplate.update(
                updateQuery,
                request.getAdultSupervisionRequired(),
                request.getFirstAidAvailable(),
                request.getTrainedStaffAvailable(),
                request.getSafetyInstructionsProvided(),
                safetyEquipmentJson,
                request.getParkingAvailable(),
                request.getRestroomsAvailable(),
                request.getFoodBeveragesAvailable(),
                request.getSeatingWaitingArea(),
                request.getBirthdayPartyBookings(),
                request.getLockerFacility(),
                request.getAccessibilityInformation(),
                amenitiesJson,
                request.getSuitableAges(),
                request.getVendorId()
        );

        if (updated == 0) {
            return jdbcTemplate.update(
                    "INSERT INTO vendor_play_details " +
                    "(vendor_id, adult_supervision_required, first_aid_available, trained_staff_available, " +
                    "safety_instructions_provided, safety_equipment, parking_available, restrooms_available, " +
                    "food_beverages_available, seating_waiting_area, birthday_party_bookings, locker_facility, " +
                    "accessibility_information, amenities_list, suitable_ages) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    request.getVendorId(),
                    request.getAdultSupervisionRequired(),
                    request.getFirstAidAvailable(),
                    request.getTrainedStaffAvailable(),
                    request.getSafetyInstructionsProvided(),
                    safetyEquipmentJson,
                    request.getParkingAvailable(),
                    request.getRestroomsAvailable(),
                    request.getFoodBeveragesAvailable(),
                    request.getSeatingWaitingArea(),
                    request.getBirthdayPartyBookings(),
                    request.getLockerFacility(),
                    request.getAccessibilityInformation(),
                    amenitiesJson,
                    request.getSuitableAges()
            );
        }

        return updated;
    }
}