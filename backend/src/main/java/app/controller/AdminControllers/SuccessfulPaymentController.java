package app.controller.AdminControllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import app.dto.SuccessfulPaymentMethodDTO;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.service.PaymentService;

// Controller registration disabled.
// Successful payment APIs are handled by AdminPaymentController.

// @RestController
@RequestMapping("/api/admin")
public class SuccessfulPaymentController {

    private final PaymentService paymentService;

    public SuccessfulPaymentController(
            PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    // ==========================================
    // SUCCESSFUL PAYMENT SUMMARY
    // ==========================================

    @GetMapping("/payments/successful/summary")
    public SuccessfulPaymentSummary getSuccessfulPaymentSummary() {

        return paymentService.getSuccessfulPaymentSummary();
    }

    // ==========================================
    // SUCCESSFUL PAYMENT TRENDS
    // ==========================================

    @GetMapping("/payments/successful/trends")
    public List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(

            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return paymentService.getSuccessfulPaymentTrends(
                startDate,
                endDate
        );
    }

    // ==========================================
    // SUCCESSFUL PAYMENT METHODS
    // ==========================================

    @GetMapping("/payments/successful/methods")
    public List<SuccessfulPaymentMethodDTO> getSuccessfulPaymentMethods() {

        return paymentService.getSuccessfulPaymentMethods();
    }

    // ==========================================
    // SUCCESSFUL PAYMENTS WITH PAGINATION
    // ==========================================

    @GetMapping("/payments/successful")
    public ResponseEntity<?> getSuccessfulPayments(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false)
            String transactionId,

            @RequestParam(required = false)
            String customerName,

            @RequestParam(required = false)
            String paymentMethod,

            @RequestParam(required = false)
            String gateway,

            @RequestParam(defaultValue = "paymentDate")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String sortDirection) {

        if (page < 0) {

            return ResponseEntity.badRequest()
                    .body("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {

            return ResponseEntity.badRequest()
                    .body("Page size must be between 1 and 100");
        }

        return ResponseEntity.ok(
                paymentService.getSuccessfulPaymentsPaginated(
                        page,
                        size,
                        transactionId,
                        customerName,
                        paymentMethod,
                        gateway,
                        sortBy,
                        sortDirection
                )
        );
    }

    // ==========================================
    // EXPORT SUCCESSFUL PAYMENTS
    // ==========================================

    @GetMapping(
            value = "/payments/successful/export",
            produces = "text/csv"
    )
    public ResponseEntity<String> exportSuccessfulPayments(

            @RequestParam(required = false)
            String transactionId,

            @RequestParam(required = false)
            String customerName,

            @RequestParam(required = false)
            String paymentMethod,

            @RequestParam(required = false)
            String gateway) {

        String csv =
                paymentService.exportSuccessfulPaymentsCsv(
                        transactionId,
                        customerName,
                        paymentMethod,
                        gateway
                );

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=successful_payments.csv"
                )
                .contentType(
                        MediaType.valueOf("text/csv")
                )
                .body(csv);
    }
}