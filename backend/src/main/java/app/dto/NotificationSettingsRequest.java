package app.dto;


import jakarta.validation.constraints.NotNull;


import lombok.Data;

@Data
public class NotificationSettingsRequest {


    @NotNull(message = "Email notification setting is required")
    private Boolean emailEnabled;

    @NotNull(message = "SMS notification setting is required")
    private Boolean smsEnabled;

    @NotNull(message = "Push notification setting is required")

    


    private Boolean pushEnabled;
}