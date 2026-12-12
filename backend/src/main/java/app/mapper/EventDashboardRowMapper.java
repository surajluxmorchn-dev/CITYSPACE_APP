package app.mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import app.entity.*;
import app.dto.*;

@Component
public class EventDashboardRowMapper {
    @Autowired
    private ObjectMapper objectMapper;

    public RowMapper<EventArtist> eventArtistMapper() {
        return (rs, rowNum) -> {
            EventArtist value = new EventArtist();

            value.setId(rs.getObject("id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setArtistName(rs.getString("artist_name"));

            value.setArtistBio(rs.getString("artist_bio"));

            value.setArtistImage(rs.getString("artist_image"));

            value.setHighlights(rs.getString("highlights"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<EventBooking> eventBookingMapper() {
        return (rs, rowNum) -> {
            EventBooking value = new EventBooking();

            value.setBookingId(rs.getString("booking_id"));

            value.setUserId(rs.getString("user_id"));

            value.setVendorId(rs.getString("vendor_id"));

            value.setEventId(rs.getString("event_id"));

            value.setBookingDate(rs.getString("booking_date"));

            value.setNumberOfTickets(rs.getObject("number_of_tickets", Integer.class));

            value.setAmount(rs.getBigDecimal("amount"));

            value.setStatus(rs.getString("status"));

            value.setSlotId(rs.getString("slot_id"));

            value.setTicketCategoryId(rs.getString("ticket_category_id"));

            value.setTicketTier(rs.getString("ticket_tier"));

            value.setTicketPrice(rs.getBigDecimal("ticket_price"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            value.setCustomerName(rs.getString("customer_name"));

            value.setEventName(rs.getString("event_name"));

            value.setEventDate(rs.getString("event_date"));

            return value;

        };

    }

    public RowMapper<EventGuidelines> eventGuidelinesMapper() {
        return (rs, rowNum) -> {
            EventGuidelines value = new EventGuidelines();

            value.setGuidelineId(rs.getObject("guideline_id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setInclusions(rs.getString("inclusions"));

            value.setGuidelines(rs.getString("guidelines"));

            value.setCancellationPolicy(rs.getString("cancellation_policy"));

            value.setFaqs(rs.getString("faqs"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<EventOffer> eventOfferMapper() {
        return (rs, rowNum) -> {
            EventOffer value = new EventOffer();

            value.setOfferId(rs.getString("offer_id"));

            value.setEventId(rs.getString("event_id"));

            value.setOfferTitle(rs.getString("offer_title"));

            value.setDescription(rs.getString("description"));

            value.setStartDate(rs.getObject("start_date", LocalDate.class));

            value.setEndDate(rs.getObject("end_date", LocalDate.class));

            value.setSlotsLeft(rs.getObject("slots_left", Integer.class));

            value.setBookingRequired(rs.getObject("booking_required", Boolean.class));

            value.setStatus(rs.getString("status"));

            value.setEventName(rs.getString("event_name"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<EventPhoto> eventPhotoMapper() {
        return (rs, rowNum) -> {
            EventPhoto value = new EventPhoto();

            value.setPhotoId(rs.getObject("photo_id", Long.class));

            value.setEventId(rs.getString("event_id"));

            value.setPhotoName(rs.getString("photo_name"));

            value.setPhotoPath(rs.getString("photo_path"));

            value.setFileType(rs.getString("file_type"));

            value.setFileSize(rs.getObject("file_size", Long.class));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<Event> eventMapper() {
        return (rs, rowNum) -> {
            Event value = new Event();

            value.setId(rs.getString("id"));

            value.setVendorId(rs.getString("vendor_id"));

            value.setUserId(rs.getString("user_id"));

            value.setEventName(rs.getString("event_name"));

            value.setEventDate(rs.getString("event_date"));

            value.setEventLocation(rs.getString("event_location"));

            value.setEventDescription(rs.getString("event_description"));

            String eventImages = rs.getString("event_images");
            try {
                value.setEventImages(eventImages == null
                        ? new ArrayList<>()
                        : objectMapper.readValue(eventImages, new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException exception) {
                throw new SQLException("Unable to read event image list", exception);
            }

            value.setEventTime(rs.getString("event_time"));

            value.setEventStatus(rs.getString("event_status"));

            value.setMostVisited(rs.getObject("most_visited", Long.class));

            value.setEventPrice(rs.getBigDecimal("event_price"));

            value.setLatitude(rs.getObject("latitude", Double.class));

            value.setPhoneNo(rs.getString("phone_no"));

            value.setLongitude(rs.getObject("longitude", Double.class));

            value.setCategoryId(rs.getString("category_id"));

            value.setCategoryName(rs.getString("category_name"));

            value.setSubcategoryId(rs.getString("subcategory_id"));

            value.setSubcategoryName(rs.getString("subcategory_name"));

            value.setRating(rs.getObject("rating", Double.class));

            value.setArtistName(rs.getString("artist_name"));

            value.setArtistBio(rs.getString("artist_bio"));

            value.setArtistImage(rs.getString("artist_image"));

            value.setArtistHighlights(rs.getString("artist_highlights"));

            value.setVipMultiplier(rs.getObject("vip_multiplier", Double.class));

            value.setPremiumMultiplier(rs.getObject("premium_multiplier", Double.class));

            value.setDurationMinutes(rs.getObject("duration_minutes", Integer.class));

            value.setAgeLimit(rs.getObject("age_limit", Integer.class));

            value.setOrganizer(rs.getString("organizer"));

            value.setVenueName(rs.getString("venue_name"));

            value.setAddress(rs.getString("address"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setCreatedBy(rs.getString("created_by"));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            value.setUpdatedBy(rs.getString("updated_by"));

            return value;

        };

    }

    public RowMapper<EventSettingsDto> eventSettingsDtoMapper() {
        return (rs, rowNum) -> {
            EventSettingsDto value = new EventSettingsDto();

            value.setVendorId(rs.getString("vendor_id"));

            value.setVendorName(rs.getString("vendor_name"));

            value.setBusinessName(rs.getString("business_name"));

            value.setVendorEmail(rs.getString("vendor_email"));

            value.setVendorContact(rs.getString("vendor_contact"));

            value.setBusinessLocation(rs.getString("business_location"));

            value.setOperatingHours(rs.getString("operating_hours"));

            value.setDashboardAccess(rs.getString("dashboard_access"));

            return value;

        };

    }

    public RowMapper<EventSlot> eventSlotMapper() {
        return (rs, rowNum) -> {
            EventSlot value = new EventSlot();

            value.setSlotId(rs.getString("slot_id"));

            value.setEventId(rs.getString("event_id"));

            value.setSlotDate(rs.getString("slot_date"));

            value.setSlotTime(rs.getString("slot_time"));

            value.setTotalCapacity(rs.getObject("total_capacity", Integer.class));

            value.setAvailableCapacity(rs.getObject("available_capacity", Integer.class));

            value.setStatus(rs.getString("status"));

            value.setEndTime(rs.getString("end_time"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            value.setEventName(rs.getString("event_name"));

            return value;

        };

    }

    public RowMapper<EventTicketCategory> eventTicketCategoryMapper() {
        return (rs, rowNum) -> {
            EventTicketCategory value = new EventTicketCategory();

            value.setTicketCategoryId(rs.getString("ticket_category_id"));

            value.setEventId(rs.getString("event_id"));

            value.setTier(rs.getString("tier"));

            value.setPrice(rs.getBigDecimal("price"));

            value.setCapacity(rs.getObject("capacity", Integer.class));

            value.setAvailableCapacity(rs.getObject("available_capacity", Integer.class));

            value.setPersonsPerTicket(rs.getObject("persons_per_ticket", Integer.class));

            value.setPerks(rs.getString("perks"));

            value.setStatus(rs.getString("status"));

            value.setEventName(rs.getString("event_name"));

            value.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));

            value.setUpdatedAt(rs.getObject("updated_at", LocalDateTime.class));

            return value;

        };

    }

    public RowMapper<WeeklyTicketSalesDto> weeklyTicketSalesDtoMapper() {
        return (rs, rowNum) -> {
            WeeklyTicketSalesDto value = new WeeklyTicketSalesDto();

            value.setBookingDate(rs.getString("booking_date"));

            value.setDay(rs.getString("day"));

            value.setTicketsSold(rs.getObject("tickets_sold", Long.class));

            return value;

        };

    }

}

