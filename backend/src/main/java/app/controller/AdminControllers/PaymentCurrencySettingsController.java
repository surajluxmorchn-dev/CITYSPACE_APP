package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PaymentCurrencySettingsRequest;
import app.dto.PaymentCurrencySettingsResponse;
import app.service.PaymentCurrencySettingsService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payment-settings/currency")
public class PaymentCurrencySettingsController {

    @Autowired
    private PaymentCurrencySettingsService paymentCurrencySettingsService;

    // Get Primary Currency Settings
    @GetMapping
    public ResponseEntity<PaymentCurrencySettingsResponse> getCurrencySettings() {

        PaymentCurrencySettingsResponse response =
                paymentCurrencySettingsService.getCurrencySettings();

        return ResponseEntity.ok(response);
    }

    // Create Primary Currency Settings
    @PostMapping
    public ResponseEntity<PaymentCurrencySettingsResponse> createCurrencySettings(
            @Valid @RequestBody PaymentCurrencySettingsRequest request) {

        PaymentCurrencySettingsResponse response =
                paymentCurrencySettingsService.createCurrencySettings(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update Primary Currency Settings
    @PutMapping("/{settingsId}")
    public ResponseEntity<PaymentCurrencySettingsResponse> updateCurrencySettings(
            @PathVariable Long settingsId,
            @Valid @RequestBody PaymentCurrencySettingsRequest request) {

        PaymentCurrencySettingsResponse response =
                paymentCurrencySettingsService.updateCurrencySettings(
                        settingsId, request);

        return ResponseEntity.ok(response);
    }
}