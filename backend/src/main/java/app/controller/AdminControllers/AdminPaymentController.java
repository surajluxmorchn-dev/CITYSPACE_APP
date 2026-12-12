package app.controller.AdminControllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import app.dto.PaymentFilterRequest;
import app.dto.PaymentMethodAnalytics;
import app.dto.SuccessfulPaymentFilterRequest;
import app.dto.SuccessfulPaymentPageResponse;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.dto.TransactionPageResponse;
import app.dto.FailedPaymentError;
import app.dto.FailedPaymentFilterRequest;
import app.dto.FailedPaymentInsights;
import app.dto.FailedPaymentPageResponse;
import app.dto.FailedPaymentRecoveryResponse;
import app.dto.FailedPaymentSummary;
import app.dto.TransactionSummary;
import app.dto.TransactionTrend;
import app.service.AdminPaymentService;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    @Autowired
    private AdminPaymentService adminPaymentService;


    // =====================================================
    // SCREEN 1 - TRANSACTIONS
    // =====================================================

    // 1. Transaction Dashboard Summary

    @GetMapping("/transactions/summary")
    public ResponseEntity<TransactionSummary> getTransactionSummary() {

        TransactionSummary response =
                adminPaymentService.getTransactionSummary();

        return ResponseEntity.ok(response);
    }


    // 2. Daily Transaction Trends

    @GetMapping("/transactions/trends")
    public ResponseEntity<List<TransactionTrend>> getTransactionTrends(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        List<TransactionTrend> response =
                adminPaymentService.getTransactionTrends(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }


    // 3. Transaction List with Filters and Pagination

    @GetMapping("/transactions")
    public ResponseEntity<TransactionPageResponse> getTransactions(
            @ModelAttribute PaymentFilterRequest filterRequest) {

        TransactionPageResponse response =
                adminPaymentService.getTransactions(filterRequest);

        return ResponseEntity.ok(response);
    }


    // =====================================================
    // SCREEN 2 - SUCCESSFUL PAYMENTS
    // =====================================================

    // 1. Successful Payment Summary

    @GetMapping("/successful/summary")
    public ResponseEntity<SuccessfulPaymentSummary>
            getSuccessfulPaymentSummary() {

        SuccessfulPaymentSummary response =
                adminPaymentService.getSuccessfulPaymentSummary();

        return ResponseEntity.ok(response);
    }


    // 2. Successful Payment Trends
    // Supports DAILY, WEEKLY and MONTHLY

    @GetMapping("/successful/trends")
    public ResponseEntity<List<SuccessfulPaymentTrend>>
            getSuccessfulPaymentTrends(

            @RequestParam(required = false)
            String period,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        List<SuccessfulPaymentTrend> response =
                adminPaymentService.getSuccessfulPaymentTrends(
                        period,
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }


    // 3. Payment Method Analytics

    @GetMapping("/successful/methods")
    public ResponseEntity<List<PaymentMethodAnalytics>>
            getPaymentMethodAnalytics(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        List<PaymentMethodAnalytics> response =
                adminPaymentService.getPaymentMethodAnalytics(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }


    // 4. Recent Successful Payments with Filters and Pagination

    @GetMapping("/successful")
    public ResponseEntity<SuccessfulPaymentPageResponse>
            getSuccessfulPayments(
            @ModelAttribute SuccessfulPaymentFilterRequest filterRequest) {

        SuccessfulPaymentPageResponse response =
                adminPaymentService.getSuccessfulPayments(filterRequest);

        return ResponseEntity.ok(response);
    }


    // 5. Export Successful Payments as CSV

    @GetMapping("/successful/export")
    public ResponseEntity<byte[]> exportSuccessfulPayments(

            @ModelAttribute SuccessfulPaymentFilterRequest filterRequest) {

        byte[] csvFile =
                adminPaymentService.exportSuccessfulPaymentsCsv(
                        filterRequest
                );

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType("text/csv; charset=UTF-8")
        );

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("successful-payments.csv")
                        .build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvFile);
    }


    // =====================================================
    // SCREEN 3 - FAILED PAYMENTS
    // =====================================================

    // 1. Failed Payment Summary

    @GetMapping("/failed/summary")
    public ResponseEntity<FailedPaymentSummary> getFailedPaymentSummary() {

        FailedPaymentSummary response =
                adminPaymentService.getFailedPaymentSummary();

        return ResponseEntity.ok(response);
    }


    // 2. Top Error Codes Analysis

    @GetMapping("/failed/errors")
    public ResponseEntity<List<FailedPaymentError>> getFailedPaymentErrors(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        List<FailedPaymentError> response =
                adminPaymentService.getFailedPaymentErrors(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }


    // 3. Failed Payment Insights

    @GetMapping("/failed/insights")
    public ResponseEntity<FailedPaymentInsights> getFailedPaymentInsights(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        FailedPaymentInsights response =
                adminPaymentService.getFailedPaymentInsights(
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(response);
    }


    // 4. Recent Failed Payments with Filters and Pagination

    @GetMapping("/failed")
    public ResponseEntity<FailedPaymentPageResponse> getFailedPayments(
            @ModelAttribute FailedPaymentFilterRequest filterRequest) {

        FailedPaymentPageResponse response =
                adminPaymentService.getFailedPayments(filterRequest);

        return ResponseEntity.ok(response);
    }


    // 5. Failed Payment Recovery

    @GetMapping("/failed/recovery")
    public ResponseEntity<FailedPaymentRecoveryResponse>
            getFailedPaymentRecovery() {

        FailedPaymentRecoveryResponse response =
                adminPaymentService.getFailedPaymentRecovery();

        return ResponseEntity.ok(response);
    }


    // 6. Export Failed Payments as CSV

    @GetMapping("/failed/export")
    public ResponseEntity<byte[]> exportFailedPayments(
            @ModelAttribute FailedPaymentFilterRequest filterRequest) {

        byte[] csvFile =
                adminPaymentService.exportFailedPaymentsCsv(filterRequest);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType("text/csv; charset=UTF-8")
        );

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("failed-payments.csv")
                        .build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvFile);
    }

}