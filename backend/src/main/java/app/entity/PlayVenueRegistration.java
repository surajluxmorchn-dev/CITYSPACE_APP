package app.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import app.converter.JsonListConverter;
import app.converter.JsonStringMapConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "play_venue_registration")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayVenueRegistration {

    @Id
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Column(name = "venue_name", length = 200)
    private String venueName;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "suitable_age_range", length = 100)
    private String suitableAgeRange;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "indoor_outdoor_type", length = 50)
    private String indoorOutdoorType;

    @Column(name = "adult_supervision_required")
    private Boolean adultSupervisionRequired;

    @Column(name = "first_aid_available")
    private Boolean firstAidAvailable;

    @Column(name = "safety_equipment", length = 1000)
    private String safetyEquipment;

    @Column(name = "trained_staff_available")
    private Boolean trainedStaffAvailable;

    @Column(name = "safety_instructions_provided")
    private Boolean safetyInstructionsProvided;

    @Column(name = "parking_available")
    private Boolean parkingAvailable;

    @Column(name = "restrooms_available")
    private Boolean restroomsAvailable;

    @Column(name = "food_beverages_available")
    private Boolean foodBeveragesAvailable;

    @Column(name = "seating_waiting_area")
    private Boolean seatingWaitingArea;

    @Column(name = "birthday_party_bookings")
    private Boolean birthdayPartyBookings;

    @Column(name = "locker_facility")
    private Boolean lockerFacility;

    @Column(name = "accessibility_information", length = 2000)
    private String accessibilityInformation;

    @Column(name = "venue_description", length = 4000)
    private String venueDescription;

    @Column(name = "address", length = 1000)
    private String address;

    @Convert(converter = JsonStringMapConverter.class)
    @Column(name = "working_days_hours", columnDefinition = "json")
    private Map<String, String> workingDaysHours;

    @Column(name = "contact_name", length = 200)
    private String contactName;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Convert(converter = JsonListConverter.class)
    @Column(name = "venue_images", columnDefinition = "json")
    private List<String> venueImages;

    @Column(name = "terms_accepted")
    private Boolean termsAccepted;

    @Column(name = "privacy_policy_accepted")
    private Boolean privacyPolicyAccepted;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
