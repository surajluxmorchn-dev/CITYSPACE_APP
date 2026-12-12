package app.controller.AdminControllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.NotificationMessageTemplateRequest;
import app.dto.NotificationMessageTemplateResponse;
import app.service.NotificationMessageTemplateService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/notification-settings/message-templates")
public class NotificationMessageTemplateController {

    @Autowired
    private NotificationMessageTemplateService notificationMessageTemplateService;

    // Fetch all message templates
    @GetMapping
    public ResponseEntity<List<NotificationMessageTemplateResponse>> getAllTemplates() {

        List<NotificationMessageTemplateResponse> response =
                notificationMessageTemplateService.getAllTemplates();

        return ResponseEntity.ok(response);
    }

    // Fetch message template by ID
    @GetMapping("/{templateId}")
    public ResponseEntity<NotificationMessageTemplateResponse> getTemplateById(
            @PathVariable Long templateId) {

        NotificationMessageTemplateResponse response =
                notificationMessageTemplateService.getTemplateById(templateId);

        return ResponseEntity.ok(response);
    }

    // Create a new message template
    @PostMapping
    public ResponseEntity<NotificationMessageTemplateResponse> createTemplate(
            @Valid @RequestBody NotificationMessageTemplateRequest request) {

        NotificationMessageTemplateResponse response =
                notificationMessageTemplateService.createTemplate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update an existing message template
    @PutMapping("/{templateId}")
    public ResponseEntity<NotificationMessageTemplateResponse> updateTemplate(
            @PathVariable Long templateId,
            @Valid @RequestBody NotificationMessageTemplateRequest request) {

        NotificationMessageTemplateResponse response =
                notificationMessageTemplateService.updateTemplate(templateId, request);

        return ResponseEntity.ok(response);
    }
}