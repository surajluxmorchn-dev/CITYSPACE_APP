package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.AdminPaymentDao;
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
import app.mapper.FailedPaymentErrorMapper;
import app.mapper.FailedPaymentInsightsMapper;
import app.mapper.FailedPaymentMapper;
import app.mapper.FailedPaymentSummaryMapper;
import app.mapper.PaymentMethodAnalyticsMapper;
import app.mapper.SuccessfulPaymentMapper;
import app.mapper.SuccessfulPaymentSummaryMapper;
import app.mapper.SuccessfulPaymentTrendMapper;
import app.mapper.TransactionResponseMapper;
import app.mapper.TransactionSummaryMapper;
import app.mapper.TransactionTrendMapper;

@Repository
public class AdminPaymentDaoImpl implements AdminPaymentDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionSummaryMapper transactionSummaryMapper;

    @Autowired
    private TransactionTrendMapper transactionTrendMapper;

    @Autowired
    private TransactionResponseMapper transactionResponseMapper;

    @Autowired
    private SuccessfulPaymentTrendMapper successfulPaymentTrendMapper;

    @Autowired
    private PaymentMethodAnalyticsMapper paymentMethodAnalyticsMapper;

    @Autowired
    private SuccessfulPaymentMapper successfulPaymentMapper;

    @Autowired
    private SuccessfulPaymentSummaryMapper successfulPaymentSummaryMapper;

    @Autowired
    private FailedPaymentSummaryMapper failedPaymentSummaryMapper;

    @Autowired
    private FailedPaymentErrorMapper failedPaymentErrorMapper;

    @Autowired
    private FailedPaymentInsightsMapper failedPaymentInsightsMapper;

    @Autowired
    private FailedPaymentMapper failedPaymentMapper;

    // =========================================
    // SQL PROPERTIES
    // =========================================

    @Value("${payment.getTransactionSummary}")
    private String getTransactionSummaryQuery;

    @Value("${payment.getTransactionTrends}")
    private String getTransactionTrendsQuery;

    @Value("${payment.getTransactions}")
    private String getTransactionsQuery;

    @Value("${payment.getTransactionCount}")
    private String getTransactionCountQuery;

    @Value("${payment.getSuccessfulPaymentTrends}")
    private String getSuccessfulPaymentTrendsQuery;

    @Value("${payment.getPaymentMethodAnalytics}")
    private String getPaymentMethodAnalyticsQuery;

    @Value("${payment.getSuccessfulPayments}")
    private String getSuccessfulPaymentsQuery;

    @Value("${payment.getSuccessfulPaymentCount}")
    private String getSuccessfulPaymentCountQuery;

    @Value("${payment.getSuccessfulPaymentSummary}")
    private String getSuccessfulPaymentSummaryQuery;

    @Value("${payment.getSuccessfulPaymentsForExport}")
    private String getSuccessfulPaymentsForExportQuery;

    @Value("${payment.getFailedPaymentSummary}")
    private String getFailedPaymentSummaryQuery;

    @Value("${payment.getFailedPaymentErrors}")
    private String getFailedPaymentErrorsQuery;

    @Value("${payment.getFailedPaymentInsights}")
    private String getFailedPaymentInsightsQuery;

    @Value("${payment.getFailedPayments}")
    private String getFailedPaymentsQuery;

    @Value("${payment.getFailedPaymentsCount}")
    private String getFailedPaymentsCountQuery;

    @Value("${payment.getFailedPaymentRecovery}")
    private String getFailedPaymentRecoveryQuery;

    @Value("${payment.getFailedPaymentRecoveryRecords}")
    private String getFailedPaymentRecoveryRecordsQuery;

    @Value("${payment.getFailedPaymentsForExport}")
    private String getFailedPaymentsForExportQuery;


    // =========================================
    // SCREEN 1 - TRANSACTIONS
    // =========================================

    // 1. Transaction Summary

    @Override
    public TransactionSummary getTransactionSummary() {

        return jdbcTemplate.queryForObject(
                getTransactionSummaryQuery,
                transactionSummaryMapper
        );
    }


    // 2. Transaction Trends

    @Override
    public List<TransactionTrend> getTransactionTrends(
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                getTransactionTrendsQuery,
                transactionTrendMapper,
                startDate,
                endDate
        );
    }


    // 3. Transaction List

    @Override
    public List<TransactionResponse> getTransactions(
            PaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        String sortColumn = getSortColumn(
                filterRequest.getSortBy()
        );

        String sortDirection = getValidatedSortDirection(
                filterRequest.getSortDirection()
        );

        String finalQuery = String.format(
                getTransactionsQuery,
                sortColumn,
                sortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                transactionResponseMapper,

                filterRequest.getSearch(),
                filterRequest.getSearch(),
                filterRequest.getSearch(),
                filterRequest.getSearch(),

                filterRequest.getPaymentStatus(),
                filterRequest.getPaymentStatus(),

                filterRequest.getPaymentType(),
                filterRequest.getPaymentType(),

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive,

                filterRequest.getSize(),
                filterRequest.getPage() * filterRequest.getSize()
        );
    }


    // 4. Transaction Count

    @Override
    public Long getTransactionCount(
            PaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        Long count = jdbcTemplate.queryForObject(
                getTransactionCountQuery,
                Long.class,

                filterRequest.getSearch(),
                filterRequest.getSearch(),
                filterRequest.getSearch(),
                filterRequest.getSearch(),

                filterRequest.getPaymentStatus(),
                filterRequest.getPaymentStatus(),

                filterRequest.getPaymentType(),
                filterRequest.getPaymentType(),

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive
        );

        return count != null ? count : 0L;
    }


    // 5. Transaction Sorting Validation

    private String getSortColumn(String sortBy) {

        if (sortBy == null) {
            return "p.created_at";
        }

        switch (sortBy) {

            case "amount":
                return "p.amount";

            case "paymentStatus":
                return "p.payment_status";

            case "paymentMethod":
                return "p.payment_type";

            case "transactionId":
                return "p.razorpay_payment_id";

            case "paymentDate":
            default:
                return "p.created_at";
        }
    }


    // =========================================
    // SCREEN 2 - SUCCESSFUL PAYMENTS
    // =========================================

    // 1. Successful Payment Trends

    @Override
    public List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            String period,
            LocalDate startDate,
            LocalDate endExclusive) {

        return jdbcTemplate.query(
                getSuccessfulPaymentTrendsQuery,
                successfulPaymentTrendMapper,
                period,
                startDate,
                endExclusive
        );
    }


    // 2. Payment Method Analytics

    @Override
    public List<PaymentMethodAnalytics> getPaymentMethodAnalytics(
            LocalDate startDate,
            LocalDate endExclusive) {

        return jdbcTemplate.query(
                getPaymentMethodAnalyticsQuery,
                paymentMethodAnalyticsMapper,
                startDate,
                endExclusive
        );
    }


    // 3. Recent Successful Payments with Pagination

    @Override
    public List<SuccessfulPayment> getSuccessfulPayments(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        String sortColumn = getSuccessfulPaymentSortColumn(
                filterRequest.getSortBy()
        );

        String sortDirection = getValidatedSortDirection(
                filterRequest.getSortDirection()
        );

        String finalQuery = String.format(
                getSuccessfulPaymentsQuery,
                sortColumn,
                sortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                successfulPaymentMapper,

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive,

                filterRequest.getSize(),
                filterRequest.getPage() * filterRequest.getSize()
        );
    }


    // 4. Successful Payment Count

    @Override
    public Long getSuccessfulPaymentCount(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        Long count = jdbcTemplate.queryForObject(
                getSuccessfulPaymentCountQuery,
                Long.class,

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive
        );

        return count != null ? count : 0L;
    }


    // 5. Successful Payment Sorting Validation

    private String getSuccessfulPaymentSortColumn(String sortBy) {

        if (sortBy == null) {
            return "p.created_at";
        }

        switch (sortBy) {

            case "amount":
                return "p.amount";

            case "paymentMethod":
                return "p.payment_type";

            case "transactionId":
                return "p.razorpay_payment_id";

            case "paymentDate":
            default:
                return "p.created_at";
        }
    }


    // Sorting Direction Validation

    private String getValidatedSortDirection(String sortDirection) {

        if ("ASC".equalsIgnoreCase(sortDirection)) {
            return "ASC";
        }

        return "DESC";
    }


    // 6. Successful Payment Summary

    @Override
    public SuccessfulPaymentSummary getSuccessfulPaymentSummary() {

        return jdbcTemplate.queryForObject(
                getSuccessfulPaymentSummaryQuery,
                successfulPaymentSummaryMapper
        );
    }


    // 7. Export Successful Payments

    @Override
    public List<SuccessfulPayment> getSuccessfulPaymentsForExport(
            SuccessfulPaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        String sortColumn = getSuccessfulPaymentSortColumn(
                filterRequest.getSortBy()
        );

        String sortDirection = getValidatedSortDirection(
                filterRequest.getSortDirection()
        );

        String finalQuery = String.format(
                getSuccessfulPaymentsForExportQuery,
                sortColumn,
                sortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                successfulPaymentMapper,

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive
        );
    }


    // =========================================
    // SCREEN 3 - FAILED PAYMENTS
    // =========================================

    // 1. Failed Payment Summary

    @Override
    public FailedPaymentSummary getFailedPaymentSummary() {

        return jdbcTemplate.queryForObject(
                getFailedPaymentSummaryQuery,
                failedPaymentSummaryMapper
        );
    }


    // 2. Top Error Codes Analysis

    @Override
    public List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate,
            LocalDate endExclusive) {

        return jdbcTemplate.query(
                getFailedPaymentErrorsQuery,
                failedPaymentErrorMapper,

                startDate,
                startDate,

                endExclusive,
                endExclusive,

                startDate,
                startDate,

                endExclusive,
                endExclusive
        );
    }


    // 3. Failed Payment Insights

    @Override
    public FailedPaymentInsights getFailedPaymentInsights(
            LocalDate startDate,
            LocalDate endExclusive) {

        return jdbcTemplate.queryForObject(
                getFailedPaymentInsightsQuery,
                failedPaymentInsightsMapper,
                startDate,
                startDate,
                endExclusive,
                endExclusive
        );
    }


    // 4. Recent Failed Payments

    @Override
    public List<FailedPayment> getFailedPayments(
            LocalDate startDate,
            LocalDate endExclusive,
            String errorCode,
            String paymentType,
            int limit,
            int offset,
            String sortColumn,
            String sortDirection) {

        String validatedSortColumn = getFailedPaymentSortColumn(sortColumn);

        String validatedSortDirection = getValidatedSortDirection(sortDirection);

        String finalQuery = String.format(
                getFailedPaymentsQuery,
                validatedSortColumn,
                validatedSortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                failedPaymentMapper,

                startDate,
                startDate,

                endExclusive,
                endExclusive,

                errorCode,
                errorCode,

                paymentType,
                paymentType,

                limit,
                offset
        );
    }


    // 5. Recent Failed Payments Count

    @Override
    public Long getFailedPaymentsCount(
            LocalDate startDate,
            LocalDate endExclusive,
            String errorCode,
            String paymentType) {

        Long count = jdbcTemplate.queryForObject(
                getFailedPaymentsCountQuery,
                Long.class,

                startDate,
                startDate,

                endExclusive,
                endExclusive,

                errorCode,
                errorCode,

                paymentType,
                paymentType
        );

        return count != null ? count : 0L;
    }


    // 6. Failed Payment Sorting Validation

    private String getFailedPaymentSortColumn(String sortBy) {

        if (sortBy == null) {
            return "p.created_at";
        }

        switch (sortBy) {

            case "amount":
                return "p.amount";

            case "paymentMethod":
                return "p.payment_type";

            case "transactionId":
                return "p.razorpay_payment_id";

            case "errorCode":
                return "fd.error_code";

            case "paymentDate":
            default:
                return "p.created_at";
        }
    }


    // =========================================
    // SCREEN 4 - FAILED PAYMENT RECOVERY
    // =========================================

    // 1. Failed Payment Recovery Summary

    @Override
    public FailedPaymentRecoveryResponse getFailedPaymentRecovery() {

        return jdbcTemplate.queryForObject(
                getFailedPaymentRecoveryQuery,
                BeanPropertyRowMapper.newInstance(
                        FailedPaymentRecoveryResponse.class
                )
        );
    }


    // 2. Failed Payment Recovery Records

    @Override
    public List<FailedPaymentRecoveryRecord> getFailedPaymentRecoveryRecords() {

        return jdbcTemplate.query(
                getFailedPaymentRecoveryRecordsQuery,
                BeanPropertyRowMapper.newInstance(
                        FailedPaymentRecoveryRecord.class
                )
        );
    }


    // 3. Export Failed Payments

    @Override
    public List<FailedPayment> getFailedPaymentsForExport(
            FailedPaymentFilterRequest filterRequest,
            LocalDate endExclusive) {

        String sortColumn = getFailedPaymentSortColumn(
                filterRequest.getSortBy()
        );

        String sortDirection = getValidatedSortDirection(
                filterRequest.getSortDirection()
        );

        String finalQuery = String.format(
                getFailedPaymentsForExportQuery,
                sortColumn,
                sortDirection
        );

        return jdbcTemplate.query(
                finalQuery,
                failedPaymentMapper,

                filterRequest.getStartDate(),
                filterRequest.getStartDate(),

                endExclusive,
                endExclusive,

                filterRequest.getErrorCode(),
                filterRequest.getErrorCode(),

                filterRequest.getPaymentType(),
                filterRequest.getPaymentType()
        );
    }
}