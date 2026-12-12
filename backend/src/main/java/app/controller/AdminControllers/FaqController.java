package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.FaqRequest;
import app.dto.FaqResponse;
import app.service.FaqService;

@RestController
@RequestMapping("/api/admin/content/faqs")
@CrossOrigin(origins = "http://localhost:5173")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    // Get all FAQs with optional filters
    @GetMapping
    public ResponseEntity<List<FaqResponse>> getAllFaqs(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                faqService.getAllFaqs(category, status));
    }

    // Get FAQ by ID
    @GetMapping("/{id}")
    public ResponseEntity<FaqResponse> getFaqById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                faqService.getFaqById(id));
    }

    // Create FAQ
    @PostMapping
    public ResponseEntity<FaqResponse> createFaq(
            @RequestBody FaqRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(faqService.createFaq(request));
    }

    // Update FAQ
    @PutMapping("/{id}")
    public ResponseEntity<FaqResponse> updateFaq(
            @PathVariable Long id,
            @RequestBody FaqRequest request) {

        return ResponseEntity.ok(
                faqService.updateFaq(id, request));
    }

    // Delete FAQ
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFaq(
            @PathVariable Long id) {

        faqService.deleteFaq(id);

        return ResponseEntity.ok(
                "FAQ deleted successfully");
    }
}