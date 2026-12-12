package app.controller.AdminControllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.EmailTemplateRequest;
import app.dto.EmailTemplateResponse;
import app.service.EmailTemplateService;

@RestController
@RequestMapping("/api/admin/email-templates")
@CrossOrigin(origins = "*")
public class EmailTemplateController {

    @Autowired
    private EmailTemplateService emailTemplateService;

    @GetMapping
    public ResponseEntity<List<EmailTemplateResponse>> getAllTemplates() {

        return ResponseEntity.ok(
                emailTemplateService.getAllTemplates());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailTemplateResponse> getTemplateById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                emailTemplateService.getTemplateById(id));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createTemplate(
            @RequestBody EmailTemplateRequest request) {

        Long id = emailTemplateService.createTemplate(request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Email template created successfully");
        response.put("id", id);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateTemplate(
            @PathVariable Long id,
            @RequestBody EmailTemplateRequest request) {

        boolean updated =
                emailTemplateService.updateTemplate(id, request);

        Map<String, String> response = new HashMap<>();
        response.put("message", updated
                ? "Email template updated successfully"
                : "Email template was not updated");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTemplate(
            @PathVariable Long id) {

        boolean deleted = emailTemplateService.deleteTemplate(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", deleted
                ? "Email template deleted successfully"
                : "Email template was not deleted");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<EmailTemplateResponse>> searchTemplates(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                emailTemplateService.searchTemplates(
                        keyword, category, status));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Integer>> getStatistics() {

        Map<String, Integer> statistics = new HashMap<>();

        statistics.put("totalTemplates",
                emailTemplateService.getTotalTemplates());

        statistics.put("activeTemplates",
                emailTemplateService.getActiveTemplates());

        statistics.put("inactiveTemplates",
                emailTemplateService.getInactiveTemplates());

        return ResponseEntity.ok(statistics);
    }
}