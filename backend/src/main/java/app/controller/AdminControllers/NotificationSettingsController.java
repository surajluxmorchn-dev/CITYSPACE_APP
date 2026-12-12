package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.NotificationSettingsRequest;
import app.dto.NotificationSettingsResponse;
import app.service.NotificationSettingsService;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/notification-settings")

public class NotificationSettingsController {

    @Autowired
    private NotificationSettingsService notificationSettingsService;

    // Get current notification settings
    @GetMapping
    public ResponseEntity<NotificationSettingsResponse> getNotificationSettings() {

        NotificationSettingsResponse response =
                notificationSettingsService.getNotificationSettings();

        return ResponseEntity.ok(response);
    }

    // Update notification settings
    @PutMapping
    public ResponseEntity<NotificationSettingsResponse> updateNotificationSettings(
            @RequestBody NotificationSettingsRequest request) {

        NotificationSettingsResponse response =
                notificationSettingsService.updateNotificationSettings(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}