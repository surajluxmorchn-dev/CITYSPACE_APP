package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.dto.PaymentFilterRequest;
import app.dto.PaymentMethodAnalytics;
import app.dto.SuccessfulPayment;
import app.dto.SuccessfulPaymentFilterRequest;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.dto.FailedPayment;
import app.dto.FailedPaymentError;
import app.dto.FailedPaymentFilterRequest;
import app.dto.FailedPaymentInsights;
import app.dto.FailedPaymentRecoveryRecord;
import app.dto.FailedPaymentRecoveryResponse;
import app.dto.FailedPaymentSummary;

import app.dto.TransactionResponse;
import app.dto.TransactionSummary;
import app.dto.TransactionTrend;

public interface AdminPaymentDao {

    // 1. Get transaction dashboard summary
    TransactionSummary getTransactionSummary();

    // 2. Get daily transaction trends
    List<TransactionTrend> getTransactionTrends(
            LocalDate startDate,
            LocalDate endDate
    );

  

    // 4. Get transaction list with filters and pagination
    List<TransactionResponse> getTransactions(
            PaymentFilterRequest filterRequest,
            LocalDate endExclusive
    );

    // 5. Get total transaction count based on filters
    Long getTransactionCount(
            PaymentFilterRequest filterRequest,
            LocalDate endExclusive
    );
    
    List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            String period,
            LocalDate startDate,
            LocalDate endExclusive
    );
    
    List<PaymentMethodAnalytics> getPaymentMethodAnalytics(
            LocalDate startDate,
            LocalDate endExclusive
    );
    
 // Screen 2 - Recent Successful Payments

    List<SuccessfulPayment> getSuccessfulPayments(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive
    );

    Long getSuccessfulPaymentCount(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive
    );
    
    SuccessfulPaymentSummary getSuccessfulPaymentSummary();
    
 // 6. Export Successful Payments
    List<SuccessfulPayment> getSuccessfulPaymentsForExport(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive
    );
    
    FailedPaymentSummary getFailedPaymentSummary();
    
 // Screen 3 - Top Error Codes

    List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate,
            LocalDate endExclusive
    );
    
    FailedPaymentInsights getFailedPaymentInsights(
            LocalDate startDate,
            LocalDate endExclusive
    );
    
 // 4. Recent Failed Payments
    List<FailedPayment> getFailedPayments(
            LocalDate startDate,
            LocalDate endExclusive,
            String errorCode,
            String paymentType,
            int limit,
            int offset,
            String sortColumn,
            String sortDirection
    );
    
 // 5. Recent Failed Payments Count
    Long getFailedPaymentsCount(
            LocalDate startDate,
            LocalDate endExclusive,
            String errorCode,
            String paymentType
    );
    
  //=========================================
 // SCREEN 3 - FAILED PAYMENT RECOVERY
 //=========================================

 // 5. Get Failed Payment Recovery Summary

 FailedPaymentRecoveryResponse getFailedPaymentRecovery();

 // 6. Get Failed Payment Recovery Records

 List<FailedPaymentRecoveryRecord> getFailedPaymentRecoveryRecords();
 
//6. Export Failed Payments
List<FailedPayment> getFailedPaymentsForExport(
      FailedPaymentFilterRequest filterRequest,
      LocalDate endExclusive
);
}