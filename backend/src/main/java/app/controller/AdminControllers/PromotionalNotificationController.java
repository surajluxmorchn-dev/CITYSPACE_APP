package app.controller.AdminControllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PromotionalNotificationRequest;
import app.dto.PromotionalNotificationResponse;
import app.service.PromotionalNotificationService;

@RestController
@RequestMapping("/api/admin/promotional-notifications")
@CrossOrigin(origins = "*")
public class PromotionalNotificationController {

    private final PromotionalNotificationService promotionalNotificationService;

    public PromotionalNotificationController(
            PromotionalNotificationService promotionalNotificationService) {
        this.promotionalNotificationService =
                promotionalNotificationService;
    }

    // Get all promotional notifications
    
    @GetMapping
    public ResponseEntity<List<PromotionalNotificationResponse>> getAllPromotions() {

        return ResponseEntity.ok(
                promotionalNotificationService.getAllPromotions());
    }

    // Get promotional notification by ID
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getPromotionById(@PathVariable Long id) {

        PromotionalNotificationResponse response =
                promotionalNotificationService.getPromotionById(id);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message",
                            "Promotional notification not found"));
        }

        return ResponseEntity.ok(response);
    }

    // Create promotional notification
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPromotion(
            @Valid @RequestBody PromotionalNotificationRequest request) {

        Long id = promotionalNotificationService.createPromotion(request);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("message",
                "Promotional notification created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update promotional notification
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePromotion(
            @PathVariable Long id,
            @Valid @RequestBody PromotionalNotificationRequest request) {

        boolean updated =
                promotionalNotificationService.updatePromotion(id, request);

        if (!updated) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message",
                            "Promotional notification not found"));
        }

        return ResponseEntity.ok(
                Map.of("message",
                        "Promotional notification updated successfully"));
    }

    // Delete promotional notification
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePromotion(
            @PathVariable Long id) {

        boolean deleted =
                promotionalNotificationService.deletePromotion(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message",
                            "Promotional notification not found"));
        }

        return ResponseEntity.ok(
                Map.of("message",
                        "Promotional notification deleted successfully"));
    }

    // Search and filter promotional notifications
    
    @GetMapping("/search")
    public ResponseEntity<List<PromotionalNotificationResponse>> searchPromotions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String audience,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String city) {

        return ResponseEntity.ok(
                promotionalNotificationService.searchPromotions(
                        keyword, audience, status, city));
    }

    // Promotional notification statistics
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Integer>> getStatistics() {

        return ResponseEntity.ok(
                promotionalNotificationService.getStatistics());
    }
}