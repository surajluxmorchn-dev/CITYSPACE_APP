package app.service;

import java.time.LocalDate;
import java.util.List;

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

public interface AdminPaymentService {

    // =========================================
    // SCREEN 1 - TRANSACTIONS
    // =========================================

    // 1. Transaction Dashboard Summary
    TransactionSummary getTransactionSummary();

    // 2. Daily Transaction Trends
    List<TransactionTrend> getTransactionTrends(
            LocalDate startDate,
            LocalDate endDate
    );

    // 3. Filtered Transaction Records
    TransactionPageResponse getTransactions(
            PaymentFilterRequest filterRequest
    );

    // 4. Total Transaction Count
    Long getTransactionCount(
            PaymentFilterRequest filterRequest
    );


    // =========================================
    // SCREEN 2 - SUCCESSFUL PAYMENTS
    // =========================================

    // 1. Successful Payment Summary
    SuccessfulPaymentSummary getSuccessfulPaymentSummary();

    // 2. Successful Payment Trends
    List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            String period,
            LocalDate startDate,
            LocalDate endDate
    );

    // 3. Payment Method Analytics
    List<PaymentMethodAnalytics> getPaymentMethodAnalytics(
            LocalDate startDate,
            LocalDate endDate
    );

    // 4. Recent Successful Payments
    SuccessfulPaymentPageResponse getSuccessfulPayments(
            SuccessfulPaymentFilterRequest filterRequest
    );

    // 5. Export Successful Payments as CSV
    byte[] exportSuccessfulPaymentsCsv(
            SuccessfulPaymentFilterRequest filterRequest
    );


    // =========================================
    // SCREEN 3 - FAILED PAYMENTS
    // =========================================

    // 1. Failed Payment Summary
    FailedPaymentSummary getFailedPaymentSummary();

    // 2. Top Error Codes Analysis
    List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate,
            LocalDate endDate
    );

    // 3. Failed Payment Insights
    FailedPaymentInsights getFailedPaymentInsights(
            LocalDate startDate,
            LocalDate endDate
    );

    // 4. Recent Failed Payments
    FailedPaymentPageResponse getFailedPayments(
            FailedPaymentFilterRequest filterRequest
    );

    // 5. Failed Payment Recovery
    FailedPaymentRecoveryResponse getFailedPaymentRecovery();

    // 6. Export Failed Payments as CSV
    byte[] exportFailedPaymentsCsv(
            FailedPaymentFilterRequest filterRequest
    );
}