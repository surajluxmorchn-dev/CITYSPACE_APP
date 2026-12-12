package app.controller.AdminControllers;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.service.PaymentService;

@RestController
@RequestMapping("/api/admin")
public class FailedPaymentController {

    private final PaymentService paymentService;

    public FailedPaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // ==================================================
    // GET FAILED PAYMENT TRENDS
    // ==================================================

    @GetMapping("/payments/failed/trends")
    public ResponseEntity<?> getFailedPaymentTrends(

            @RequestParam(required = false)
            String startDate,

            @RequestParam(required = false)
            String endDate) {

        try {

            LocalDate start = startDate != null
                    ? LocalDate.parse(startDate)
                    : null;

            LocalDate end = endDate != null
                    ? LocalDate.parse(endDate)
                    : null;

            if (start != null
                    && end != null
                    && start.isAfter(end)) {

                return ResponseEntity.badRequest()
                        .body(
                            "startDate cannot be after endDate"
                        );
            }

            return ResponseEntity.ok(
                    paymentService.getFailedPaymentTrends(
                            start,
                            end
                    )
            );

        } catch (DateTimeParseException e) {

            return ResponseEntity.badRequest()
                    .body(
                        "Invalid date format. Use yyyy-MM-dd"
                    );
        }
    }
}