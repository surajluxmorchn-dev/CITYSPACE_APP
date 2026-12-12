package app.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import app.dto.FailedPaymentError;
import app.dto.FailedPaymentInsight;
import app.dto.FailedPaymentLogDTO;
import app.dto.FailedPaymentRecove;
import app.dto.FailedPaymentSummary;
import app.dto.FailedPaymentTrend;
import app.dto.GatewayAnalytics;
import app.dto.SuccessfulPaymentLogDTO;
import app.dto.SuccessfulPaymentMethodDTO;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.dto.TransactionLogDTO;
import app.dto.TransactionSummary;
import app.dto.TransactionTrend;

public interface PaymentDao {

    void savePayment(
            String paymentId,
            String bookingId,
            BigDecimal bookingAmount,
            BigDecimal gstPercentage,
            BigDecimal gstAmount,
            BigDecimal convenienceFee,
            BigDecimal totalAmount,
            String paymentMethod,
            String paymentStatus,
            String transactionId
    );
    
    void updatePayment(
            String paymentId,
            String bookingId,
            String paymentStatus,
            String transactionId
    );
    // Transactions
    TransactionSummary getTransactionSummary();

    List<TransactionTrend> getTransactionTrends(
            LocalDate startDate, LocalDate endDate);

    List<GatewayAnalytics> getGatewayAnalytics();

    List<TransactionLogDTO> getTransactions(
            String search, String status, String gateway,
            String paymentMethod, LocalDate startDate, LocalDate endDate,
            int page, int size, String sortBy, String sortDirection);

    long getTransactionCount(
            String search, String status, String gateway,
            String paymentMethod, LocalDate startDate, LocalDate endDate);

    // Successful Payments
    SuccessfulPaymentSummary getSuccessfulPaymentSummary();

    BigDecimal getSuccessfulPaymentGrowthPercentage();

    List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            LocalDate startDate, LocalDate endDate);

    List<SuccessfulPaymentMethodDTO> getSuccessfulPaymentMethods();

    List<SuccessfulPaymentLogDTO> getSuccessfulPayments(int page, int size);

    List<SuccessfulPaymentLogDTO> getSuccessfulPayments(
            int page, int size, String transactionId, String customerName,
            String paymentMethod, String gateway,
            String sortBy, String sortDirection);

    long getSuccessfulPaymentCount(
            String transactionId, String customerName,
            String paymentMethod, String gateway);

    List<SuccessfulPaymentLogDTO> getSuccessfulPaymentsForExport(
            String transactionId, String customerName,
            String paymentMethod, String gateway);

    // Failed Payments
    FailedPaymentSummary getFailedPaymentSummary();

    List<FailedPaymentLogDTO> getFailedPayments(
            int page, int size, String transactionId, String customerName,
            String gateway, String paymentMethod,
            String startDate, String endDate,
            String sortBy, String sortDirection);

    long getFailedPaymentCount(
            String transactionId, String customerName,
            String gateway, String paymentMethod,
            String startDate, String endDate);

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