
package app.service;

import java.time.LocalDate;
import java.util.List;

import app.dto.*;

public interface PaymentService {

    // Transactions
    TransactionSummary getTransactionSummary();

    List<TransactionTrend> getTransactionTrends(
            LocalDate startDate, LocalDate endDate);

    List<GatewayAnalytics> getGatewayAnalytics();

    PaginatedResponseDTO<TransactionLogDTO> getTransactions(
            String search, String status, String gateway,
            String paymentMethod, LocalDate startDate, LocalDate endDate,
            int page, int size, String sortBy, String sortDirection);

    // Successful Payments
    SuccessfulPaymentSummary getSuccessfulPaymentSummary();

    List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            LocalDate startDate, LocalDate endDate);

    List<SuccessfulPaymentMethodDTO> getSuccessfulPaymentMethods();

    List<SuccessfulPaymentLogDTO> getSuccessfulPayments(int page, int size);

    PaginatedResponseDTO<SuccessfulPaymentLogDTO> getSuccessfulPaymentsPaginated(
            int page, int size, String transactionId, String customerName,
            String paymentMethod, String gateway,
            String sortBy, String sortDirection);

    String exportSuccessfulPaymentsCsv(
            String transactionId, String customerName,
            String paymentMethod, String gateway);

    // Failed Payments
    FailedPaymentSummary getFailedPaymentSummary();

    PaginatedResponseDTO<FailedPaymentLogDTO> getFailedPaymentsPaginated(
            int page, int size, String transactionId, String customerName,
            String gateway, String paymentMethod,
            String startDate, String endDate,
            String sortBy, String sortDirection);

    List<FailedPaymentTrend> getFailedPaymentTrends(
            LocalDate startDate, LocalDate endDate);

    List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate, LocalDate endDate);

    List<FailedPaymentInsight> getFailedPaymentInsights();

    FailedPaymentRecove getFailedPaymentRecovery();

    String exportFailedPaymentsCsv(
            String transactionId, String customerName,
            String gateway, String paymentMethod,
            String startDate, String endDate);
}