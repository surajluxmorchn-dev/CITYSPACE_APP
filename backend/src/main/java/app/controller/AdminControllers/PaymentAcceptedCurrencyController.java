package app.controller.AdminControllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PaymentAcceptedCurrencyRequest;
import app.dto.PaymentAcceptedCurrencyResponse;
import app.service.PaymentAcceptedCurrencyService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payment-settings/currencies")
public class PaymentAcceptedCurrencyController {

    @Autowired
    private PaymentAcceptedCurrencyService paymentAcceptedCurrencyService;

    // Get All Accepted Currencies
    @GetMapping
    public ResponseEntity<List<PaymentAcceptedCurrencyResponse>> getAllAcceptedCurrencies() {

        List<PaymentAcceptedCurrencyResponse> response =
                paymentAcceptedCurrencyService.getAllAcceptedCurrencies();

        return ResponseEntity.ok(response);
    }

    // Get Accepted Currency By ID
    @GetMapping("/{currencyId}")
    public ResponseEntity<PaymentAcceptedCurrencyResponse> getAcceptedCurrencyById(
            @PathVariable Long currencyId) {

        PaymentAcceptedCurrencyResponse response =
                paymentAcceptedCurrencyService.getAcceptedCurrencyById(currencyId);

        return ResponseEntity.ok(response);
    }

    // Add New Accepted Currency
    @PostMapping
    public ResponseEntity<PaymentAcceptedCurrencyResponse> createAcceptedCurrency(
            @Valid @RequestBody PaymentAcceptedCurrencyRequest request) {

        PaymentAcceptedCurrencyResponse response =
                paymentAcceptedCurrencyService.createAcceptedCurrency(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update Accepted Currency
    @PutMapping("/{currencyId}")
    public ResponseEntity<PaymentAcceptedCurrencyResponse> updateAcceptedCurrency(
            @PathVariable Long currencyId,
            @Valid @RequestBody PaymentAcceptedCurrencyRequest request) {

        PaymentAcceptedCurrencyResponse response =
                paymentAcceptedCurrencyService.updateAcceptedCurrency(
                        currencyId, request);

        return ResponseEntity.ok(response);
    }

    // Delete Accepted Currency
    @DeleteMapping("/{currencyId}")
    public ResponseEntity<Void> deleteAcceptedCurrency(
            @PathVariable Long currencyId) {

        paymentAcceptedCurrencyService.deleteAcceptedCurrency(currencyId);

        return ResponseEntity.noContent().build();
    }

    // Enable / Disable Accepted Currency
    @PatchMapping("/{currencyId}/status")
    public ResponseEntity<Void> updateAcceptedCurrencyStatus(
            @PathVariable Long currencyId,
            @RequestParam Boolean status) {

        paymentAcceptedCurrencyService.updateAcceptedCurrencyStatus(
                currencyId, status);

        return ResponseEntity.ok().build();
    }
}