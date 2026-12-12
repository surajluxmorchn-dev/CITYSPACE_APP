package app.controller.AdminControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PaymentGatewayConfigRequest;
import app.dto.PaymentGatewayConfigResponse;
import app.service.PaymentGatewayConfigService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payment-settings/gateway")
public class PaymentGatewayConfigController {

    @Autowired
    private PaymentGatewayConfigService paymentGatewayConfigService;

    // GET: Retrieve Razorpay Gateway Configuration
    @GetMapping
    public ResponseEntity<PaymentGatewayConfigResponse> getGatewayConfiguration() {

        PaymentGatewayConfigResponse response =
                paymentGatewayConfigService.getGatewayConfiguration();

        return ResponseEntity.ok(response);
    }

    // POST: Create Razorpay Gateway Configuration
    @PostMapping
    public ResponseEntity<PaymentGatewayConfigResponse> createGatewayConfiguration(
            @Valid @RequestBody PaymentGatewayConfigRequest request) {

        PaymentGatewayConfigResponse response =
                paymentGatewayConfigService.createGatewayConfiguration(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update Razorpay Gateway Configuration
    @PutMapping
    public ResponseEntity<PaymentGatewayConfigResponse> updateGatewayConfiguration(
            @Valid @RequestBody PaymentGatewayConfigRequest request) {

        PaymentGatewayConfigResponse response =
                paymentGatewayConfigService.updateGatewayConfiguration(request);

        return ResponseEntity.ok(response);
    }

    // PATCH: Enable / Disable Razorpay Gateway
    @PatchMapping("/status")
    public ResponseEntity<PaymentGatewayConfigResponse> updateGatewayStatus(
            @RequestParam Boolean gatewayEnabled) {

        PaymentGatewayConfigResponse response =
                paymentGatewayConfigService.updateGatewayStatus(gatewayEnabled);

        return ResponseEntity.ok(response);
    }

    // POST: Test Razorpay Gateway Connection
    @PostMapping("/test-connection")
    public ResponseEntity<PaymentGatewayConfigResponse> testGatewayConnection() {

        PaymentGatewayConfigResponse response =
                paymentGatewayConfigService.testGatewayConnection();

        return ResponseEntity.ok(response);
    }
}