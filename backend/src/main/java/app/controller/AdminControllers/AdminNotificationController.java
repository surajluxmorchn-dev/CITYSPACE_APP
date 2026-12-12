
package app.controller.AdminControllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import app.dto.AdminNotificationRequest;
import app.dto.AdminNotificationResponse;
import app.service.AdminNotificationService;

@RestController
@RequestMapping("/api/admin/content/notifications")
public class AdminNotificationController {

    private final AdminNotificationService notificationService;

    public AdminNotificationController(
            AdminNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications with optional filters
    @GetMapping
    public ResponseEntity<List<AdminNotificationResponse>> getAllNotifications(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String targetAudience,
            @RequestParam(required = false) String regionId,
            @RequestParam(required = false) String notificationType,
            @RequestParam(required = false) String keyword) {

        return ResponseEntity.ok(
                notificationService.getAllNotifications(
                        status,
                        targetAudience,
                        regionId,
                        notificationType,
                        keyword));
    }

    // Get notification by ID
    @GetMapping("/{id}")
    public ResponseEntity<AdminNotificationResponse> getNotificationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                notificationService.getNotificationById(id));
    }

    // Create notification
    @PostMapping
    public ResponseEntity<AdminNotificationResponse> createNotification(
            @RequestBody AdminNotificationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.createNotification(request));
    }

    // Update notification
    @PutMapping("/{id}")
    public ResponseEntity<AdminNotificationResponse> updateNotification(
            @PathVariable Long id,
            @RequestBody AdminNotificationRequest request) {

        return ResponseEntity.ok(
                notificationService.updateNotification(id, request));
    }

    // Upload notification media (JPG/PNG, maximum 5 MB)
    @PostMapping(
            value = "/{id}/media",
            consumes = "multipart/form-data")
    public ResponseEntity<AdminNotificationResponse> uploadNotificationMedia(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {

        return ResponseEntity.ok(
                notificationService.uploadNotificationMedia(id, file));
    }

    // Delete notification
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long id) {

        notificationService.deleteNotification(id);

        return ResponseEntity.ok(
                "Notification deleted successfully");
    }

    // Update notification status
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateNotificationStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        notificationService.updateNotificationStatus(id, status);

        return ResponseEntity.ok(
                "Notification status updated successfully");
    }
}
