package app.controller.AdminControllers;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.SmsNotificationRequest;
import app.dto.SmsNotificationResponse;
import app.service.SmsNotificationService;

@RestController
@RequestMapping("/api/admin/sms-notifications")
@CrossOrigin(origins = "*")
public class SmsNotificationController {

    @Autowired
    private SmsNotificationService notificationService;
    
   
    @GetMapping
    public ResponseEntity<List<SmsNotificationResponse>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SmsNotificationResponse> getNotificationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                notificationService.getNotificationById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createNotification(
            @Valid @RequestBody SmsNotificationRequest request) {

        Long id = notificationService.createNotification(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", id,
                        "message", "SMS notification created successfully"
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateNotification(
            @PathVariable Long id,
            @Valid @RequestBody SmsNotificationRequest request) {

        notificationService.updateNotification(id, request);

        return ResponseEntity.ok(Map.of(
                "message", "SMS notification updated successfully"
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteNotification(
            @PathVariable Long id) {

        notificationService.deleteNotification(id);

        return ResponseEntity.ok(Map.of(
                "message", "SMS notification deleted successfully"
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SmsNotificationResponse>> searchNotifications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String audience,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String city) {

        return ResponseEntity.ok(
                notificationService.searchNotifications(
                        keyword, audience, status, city));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Integer>> getStatistics() {
        return ResponseEntity.ok(notificationService.getStatistics());
    }
}