package app.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBlockSettingsDto {

    private Long settingId;

    private Long historyId;

    private boolean hideListings;

    private boolean stopNewBooking;

    private boolean holdPendingPayouts;

    private boolean sendEmails;

    private LocalDateTime createdAt;
}