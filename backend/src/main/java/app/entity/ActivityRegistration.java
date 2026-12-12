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
@Table(name = "activity_registration")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityRegistration {

    @Id
    @Column(name = "id", nullable = false, length = 50)
    private String id;

    @Column(name = "vendor_id", nullable = false, length = 50)
    private String vendorId;

    @Column(name = "activity_name", length = 200)
    private String activityName;

    @Column(name = "activity_category", length = 100)
    private String activityCategory;

    @Column(name = "provider_type", length = 100)
    private String providerType;

    @Column(name = "suitable_age_range", length = 100)
    private String suitableAgeRange;

    @Column(name = "duration")
    private Integer duration;

    @Column(name = "minimum_participants")
    private Integer minimumParticipants;

    @Column(name = "maximum_participants")
    private Integer maximumParticipants;

    @Column(name = "activity_description", length = 4000)
    private String activityDescription;

    @Column(name = "location_details", length = 1000)
    private String locationDetails;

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
    @Column(name = "activity_images", columnDefinition = "json")
    private List<String> activityImages;

    @Column(name = "terms_accepted")
    private Boolean termsAccepted;

    @Column(name = "privacy_policy_accepted")
    private Boolean privacyPolicyAccepted;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
