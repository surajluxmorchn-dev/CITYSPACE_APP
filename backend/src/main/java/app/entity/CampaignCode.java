package app.entity;

import java.time.LocalDateTime;

import app.util.CampaignType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(
    name = "campaign_codes",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_campaign_reference",
            columnNames = {
                "campaign_type",
                "reference_id"
            }
        )
    }
)
public class CampaignCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_id")
    private Long campaignId;

    @Enumerated(EnumType.STRING)
    @Column(name = "campaign_type", nullable = false)
    private CampaignType campaignType;

    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    @Column(name = "code", nullable = false,
            unique = true, length = 50)
    private String code;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}