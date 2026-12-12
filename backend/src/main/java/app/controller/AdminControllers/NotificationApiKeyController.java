package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.NotificationApiKeyRequest;
import app.dto.NotificationApiKeyResponse;
import app.dto.NotificationApiKeyFilterRequest;
import app.dto.NotificationApiKeyPageResponse;
import app.service.NotificationApiKeyService;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/notification-settings/api-keys")

public class NotificationApiKeyController {

        @Autowired
        private NotificationApiKeyService notificationApiKeyService;

        // Create a new API key
        @PostMapping
        public ResponseEntity<NotificationApiKeyResponse> createApiKey(
                        @Valid @RequestBody NotificationApiKeyRequest request) {

                NotificationApiKeyResponse response = notificationApiKeyService.createApiKey(request);

                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        // Search, filter, sort and paginate API keys
        @GetMapping
        public ResponseEntity<NotificationApiKeyPageResponse> getFilteredApiKeys(
                        @Valid @ModelAttribute NotificationApiKeyFilterRequest filterRequest) {

                NotificationApiKeyPageResponse response = notificationApiKeyService.getFilteredApiKeys(filterRequest);

                return ResponseEntity.ok(response);
        }

        // Fetch API key by ID
        @GetMapping("/{apiKeyId}")
        public ResponseEntity<NotificationApiKeyResponse> getApiKeyById(
                        @PathVariable Long apiKeyId) {

                NotificationApiKeyResponse response = notificationApiKeyService.getApiKeyById(apiKeyId);

                return ResponseEntity.ok(response);
        }

        // Revoke API key
        @PutMapping("/{apiKeyId}/revoke")
        public ResponseEntity<NotificationApiKeyResponse> revokeApiKey(
                        @Valid @PathVariable Long apiKeyId) {

                NotificationApiKeyResponse response = notificationApiKeyService.revokeApiKey(apiKeyId);

                return ResponseEntity.ok(response);
        }

        // Delete revoked API key
        @DeleteMapping("/{apiKeyId}")
        public ResponseEntity<String> deleteApiKey(
                        @PathVariable Long apiKeyId) {

                notificationApiKeyService.deleteApiKey(apiKeyId);

                return ResponseEntity.ok("API key deleted successfully");
        }
}