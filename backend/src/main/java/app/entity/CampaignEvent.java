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
    name = "campaign_events",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_campaign_event",
            columnNames = {
                "campaign_id",
                "event_id"
            }
        )
    }
)
public class CampaignEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_event_id")
    private Long campaignEventId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "event_id", nullable = false,
            length = 255)
    private String eventId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}