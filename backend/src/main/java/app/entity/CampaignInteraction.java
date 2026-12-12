package app.entity;

import java.time.LocalDateTime;

import app.util.InteractionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(
    name = "campaign_interactions",
    indexes = {
        @Index(
            name = "idx_campaign_interaction_date",
            columnList = "campaign_id,interacted_at"
        ),
        @Index(
            name = "idx_campaign_interaction_user",
            columnList = "campaign_id,user_id"
        )
    }
)
public class CampaignInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interaction_id")
    private Long interactionId;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "interaction_type", nullable = false)
    private InteractionType interactionType;

    @Column(name = "interacted_at", nullable = false)
    private LocalDateTime interactedAt;
}