
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "activities")
@Data
public class Activity {

    @Id
    @Column(nullable = false, updatable = false, length = 36)
    private String id;

    @NotBlank(message = "Activity name is required")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @NotBlank(message = "Activity category is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String category;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Size(max = 1000)
    @Column(length = 1000)
    private String tags;

    @Column
    private String duration;

    @Column
    private Integer minParticipants;

    @Column
    private Integer maxParticipants;

    @Column
    private BigDecimal price;

    @Size(max = 200)
    @Column(length = 200)
    private String venue;

    @Size(max = 255)
    @Column(length = 255)
    private String meetingPoint;

    @Size(max = 100)
    @Column(length = 100)
    private String locationType;

    @Column(columnDefinition = "LONGTEXT")
    private String image;

    private Integer days;
   
    @Size(max = 255)
    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "date")
    private LocalDate date;

    @Size(max = 50)
    @Column(name = "day", length = 50)
    private String day;

    @Column(name = "vendor_id", length = 50)
    private String vendorId;
	
	 
	 private BigDecimal rating;
    private Integer reviewCount;
    private String tags1;
    private BigDecimal distance;
    
    private String badge;
    private String badgeColor;
    public Activity() {
    }

    @PrePersist
    @PreUpdate
    private void prepareForSave() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }

    
}
