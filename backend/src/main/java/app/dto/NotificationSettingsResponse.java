package app.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class NotificationSettingsResponse {

    private Long settingsId;

    private Boolean emailEnabled;

    private Boolean smsEnabled;

    private Boolean pushEnabled;

    private LocalDateTime updatedAt;

    private String updatedBy;
}