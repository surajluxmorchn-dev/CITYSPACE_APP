package app.controller.AdminControllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PaymentTaxRateRequest;
import app.dto.PaymentTaxRateResponse;
import app.service.PaymentTaxRateService;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payment-settings/tax/rates")
public class PaymentTaxRateController {

    @Autowired
    private PaymentTaxRateService paymentTaxRateService;

    // GET: Fetch all tax rates
    @GetMapping
    public ResponseEntity<List<PaymentTaxRateResponse>> getAllTaxRates() {

        List<PaymentTaxRateResponse> response =
                paymentTaxRateService.getAllTaxRates();

        return ResponseEntity.ok(response);
    }

    // GET: Fetch tax rate by ID
    @GetMapping("/{taxRateId}")
    public ResponseEntity<PaymentTaxRateResponse> getTaxRateById(
            @PathVariable Long taxRateId) {

        PaymentTaxRateResponse response =
                paymentTaxRateService.getTaxRateById(taxRateId);

        return ResponseEntity.ok(response);
    }

    // POST: Create a new tax rate
    @PostMapping
    public ResponseEntity<PaymentTaxRateResponse> createTaxRate(
            @Valid @RequestBody PaymentTaxRateRequest request) {
        PaymentTaxRateResponse response =
                paymentTaxRateService.createTaxRate(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update existing tax rate
    @PutMapping("/{taxRateId}")
    public ResponseEntity<PaymentTaxRateResponse> updateTaxRate(
            @PathVariable Long taxRateId,
            @Valid @RequestBody PaymentTaxRateRequest request) {

        PaymentTaxRateResponse response =
                paymentTaxRateService.updateTaxRate(taxRateId, request);

        return ResponseEntity.ok(response);
    }

    // DELETE: Delete tax rate
    @DeleteMapping("/{taxRateId}")
    public ResponseEntity<Void> deleteTaxRate(
            @PathVariable Long taxRateId) {

        paymentTaxRateService.deleteTaxRate(taxRateId);

        return ResponseEntity.noContent().build();
    }

    // PATCH: Enable or disable tax rate
    @PatchMapping("/{taxRateId}/status")
    public ResponseEntity<PaymentTaxRateResponse> updateTaxRateStatus(
            @PathVariable Long taxRateId,
            @RequestParam Boolean status) {

        PaymentTaxRateResponse response =
                paymentTaxRateService.updateTaxRateStatus(
                        taxRateId, status);

        return ResponseEntity.ok(response);
    }
}