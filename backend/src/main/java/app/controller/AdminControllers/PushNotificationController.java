
package app.controller.AdminControllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PushNotificationRequest;
import app.dto.PushNotificationResponse;
import app.service.PushNotificationService;

@RestController
@RequestMapping("/api/admin/push-notifications")
@CrossOrigin(origins = "*")
public class PushNotificationController {

    @Autowired
    private PushNotificationService pushNotificationService;

    // Get all push notifications
    
    @GetMapping
    public ResponseEntity<List<PushNotificationResponse>> getAllNotifications() {

        return ResponseEntity.ok(
                pushNotificationService.getAllNotifications());
    }

    // Get notification by ID
    
    @GetMapping("/{id}")
    public ResponseEntity<PushNotificationResponse> getNotificationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pushNotificationService.getNotificationById(id));
    }

    // Create new push notification
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createNotification(
            @RequestBody PushNotificationRequest request) {

        Long id = pushNotificationService.createNotification(request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Push notification created successfully");
        response.put("id", id);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update push notification
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateNotification(
            @PathVariable Long id,
            @RequestBody PushNotificationRequest request) {

        boolean updated =
                pushNotificationService.updateNotification(id, request);

        Map<String, Object> response = new HashMap<>();

        if (updated) {
            response.put("message",
                    "Push notification updated successfully");
            return ResponseEntity.ok(response);
        }

        response.put("message", "Push notification update failed");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Delete push notification
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteNotification(
            @PathVariable Long id) {

        boolean deleted =
                pushNotificationService.deleteNotification(id);

        Map<String, Object> response = new HashMap<>();

        if (deleted) {
            response.put("message",
                    "Push notification deleted successfully");
            return ResponseEntity.ok(response);
        }

        response.put("message", "Push notification deletion failed");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Search and filter notifications
    
    @GetMapping("/search")
    public ResponseEntity<List<PushNotificationResponse>> searchNotifications(

            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String state) {

        return ResponseEntity.ok(
                pushNotificationService.searchNotifications(
                        keyword, status, region, state));
    }

    // Dashboard statistics
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Integer>> getStatistics() {

        Map<String, Integer> statistics = new HashMap<>();

        statistics.put("totalNotifications",
                pushNotificationService.getTotalNotifications());

        statistics.put("sentNotifications",
                pushNotificationService.getSentNotifications());

        statistics.put("scheduledNotifications",
                pushNotificationService.getScheduledNotifications());

        statistics.put("activeNotifications",
                pushNotificationService.getActiveNotifications());

        return ResponseEntity.ok(statistics);
    }
}
