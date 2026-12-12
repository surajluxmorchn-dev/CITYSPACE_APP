package app.controller.AdminControllers;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.GatewayAnalytics;
import app.service.PaymentService;

@RestController
@RequestMapping("/api/admin")
@Validated
public class TransactionController {

    private final PaymentService paymentService;

    public TransactionController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // ==================================================
    // GET PAYMENT GATEWAY ANALYTICS
    // ==================================================

    @GetMapping("/payments/transactions/gateways")
    public List<GatewayAnalytics> getGatewayAnalytics() {

        return paymentService.getGatewayAnalytics();
    }
}