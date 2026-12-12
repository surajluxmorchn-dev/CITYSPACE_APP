package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PaymentTaxSettingsRequest;
import app.dto.PaymentTaxSettingsResponse;
import app.service.PaymentTaxSettingsService;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payment-settings/tax")
public class PaymentTaxSettingsController {

    @Autowired
    private PaymentTaxSettingsService paymentTaxSettingsService;

    // GET: Fetch current tax settings
    @GetMapping
    public ResponseEntity<PaymentTaxSettingsResponse> getTaxSettings() {

        PaymentTaxSettingsResponse response =
                paymentTaxSettingsService.getTaxSettings();

        if (response == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(response);
    }

    // POST: Create initial tax settings
    @PostMapping
    public ResponseEntity<PaymentTaxSettingsResponse> createTaxSettings(
            @Valid @RequestBody PaymentTaxSettingsRequest request) {
        PaymentTaxSettingsResponse response =
                paymentTaxSettingsService.createTaxSettings(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update existing tax settings
    @PutMapping
    public ResponseEntity<PaymentTaxSettingsResponse> updateTaxSettings(
            @Valid @RequestBody PaymentTaxSettingsRequest request) {
        PaymentTaxSettingsResponse response =
                paymentTaxSettingsService.updateTaxSettings(request);

        return ResponseEntity.ok(response);
    }
}