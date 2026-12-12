package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Data;

@Data
@Entity
@Table(
    name = "campaign_vendors",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_campaign_vendor",
            columnNames = {
                "campaign_id",
                "vendor_id"
            }
        )
    }
)
public class CampaignVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_vendor_id")
    private Long campaignVendorId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "vendor_id", nullable = false,
            length = 50)
    private String vendorId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}