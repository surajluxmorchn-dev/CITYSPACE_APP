package app.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.AdminPaymentDao;
import app.dto.PaymentFilterRequest;
import app.dto.PaymentMethodAnalytics;
import app.dto.SuccessfulPayment;
import app.dto.SuccessfulPaymentFilterRequest;
import app.dto.SuccessfulPaymentPageResponse;
import app.dto.SuccessfulPaymentSummary;
import app.dto.SuccessfulPaymentTrend;
import app.dto.TransactionPageResponse;
import app.dto.FailedPayment;
import app.dto.FailedPaymentError;
import app.dto.FailedPaymentFilterRequest;
import app.dto.FailedPaymentInsights;
import app.dto.FailedPaymentPageResponse;
import app.dto.FailedPaymentRecoveryRecord;
import app.dto.FailedPaymentRecoveryResponse;
import app.dto.FailedPaymentSummary;
import app.dto.TransactionResponse;
import app.dto.TransactionSummary;
import app.dto.TransactionTrend;
import app.service.AdminPaymentService;

@Service
public class AdminPaymentServiceImpl implements AdminPaymentService {

    @Autowired
    private AdminPaymentDao adminPaymentDao;

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "paymentDate",
            "amount",
            "paymentStatus",
            "paymentMethod",
            "transactionId"
    );

    private static final Set<String> ALLOWED_SUCCESSFUL_PAYMENT_SORT_FIELDS =
            Set.of(
                    "paymentDate",
                    "amount",
                    "paymentMethod",
                    "transactionId"
            );

    private static final Set<String> ALLOWED_FAILED_PAYMENT_SORT_FIELDS =
            Set.of(
                    "paymentDate",
                    "amount",
                    "paymentMethod",
                    "transactionId",
                    "errorCode"
            );


    // =========================================
    // SCREEN 1 - TRANSACTION SUMMARY
    // =========================================

    @Override
    public TransactionSummary getTransactionSummary() {

        TransactionSummary summary =
                adminPaymentDao.getTransactionSummary();

        if (summary == null) {
            return new TransactionSummary();
        }

        summary.setCurrentSuccessRate(
                calculatePercentage(
                        summary.getCurrentSuccessful(),
                        summary.getCurrentTransactions()
                )
        );

        summary.setPreviousSuccessRate(
                calculatePercentage(
                        summary.getPreviousSuccessful(),
                        summary.getPreviousTransactions()
                )
        );

        summary.setTransactionVolumeChange(
                calculateGrowth(
                        summary.getCurrentVolume(),
                        summary.getPreviousVolume()
                )
        );

        summary.setPaymentAttemptsChange(
                calculateGrowth(
                        summary.getCurrentTransactions(),
                        summary.getPreviousTransactions()
                )
        );

        summary.setSuccessRateChange(
                summary.getCurrentSuccessRate() != null
                        && summary.getPreviousSuccessRate() != null
                        ? summary.getCurrentSuccessRate()
                                .subtract(summary.getPreviousSuccessRate())
                        : null
        );

        summary.setAverageTicketChange(
                calculateGrowth(
                        summary.getCurrentAverageTicket(),
                        summary.getPreviousAverageTicket()
                )
        );

        return summary;
    }


    // =========================================
    // SCREEN 2 - SUCCESSFUL PAYMENT SUMMARY
    // =========================================

    @Override
    public SuccessfulPaymentSummary getSuccessfulPaymentSummary() {

        SuccessfulPaymentSummary summary =
                adminPaymentDao.getSuccessfulPaymentSummary();

        if (summary == null) {
            return new SuccessfulPaymentSummary();
        }

        summary.setSuccessfulPaymentsGrowth(
                calculateGrowth(
                        summary.getTotalSuccessfulPayments(),
                        summary.getPreviousSuccessfulPayments()
                )
        );

        summary.setTotalAmountGrowth(
                calculateGrowth(
                        summary.getTotalAmountReceived(),
                        summary.getPreviousTotalAmount()
                )
        );

        summary.setAveragePaymentGrowth(
                calculateGrowth(
                        summary.getAveragePaymentAmount(),
                        summary.getPreviousAveragePaymentAmount()
                )
        );

        if (summary.getSuccessRate() != null
                && summary.getPreviousSuccessRate() != null) {

            summary.setSuccessRateGrowth(
                    summary.getSuccessRate()
                            .subtract(summary.getPreviousSuccessRate())
                            .setScale(2, RoundingMode.HALF_UP)
            );

        } else {
            summary.setSuccessRateGrowth(null);
        }

        return summary;
    }


    // =========================================
    // SCREEN 2 - SUCCESSFUL PAYMENT TRENDS
    // =========================================

    @Override
    public List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            String period,
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate effectiveEndDate = endDate != null
                ? endDate
                : LocalDate.now();

        LocalDate effectiveStartDate = startDate != null
                ? startDate
                : effectiveEndDate.minusDays(29);

        validateDateRange(effectiveStartDate, effectiveEndDate);

        String effectivePeriod = period == null
                ? "DAILY"
                : period.trim().toUpperCase(Locale.ROOT);

        if (!Set.of("DAILY", "WEEKLY", "MONTHLY")
                .contains(effectivePeriod)) {

            throw new IllegalArgumentException(
                    "Invalid period. Allowed values are DAILY, WEEKLY, MONTHLY."
            );
        }

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        List<SuccessfulPaymentTrend> trends =
                adminPaymentDao.getSuccessfulPaymentTrends(
                        effectivePeriod,
                        effectiveStartDate,
                        endExclusive
                );

        if (trends == null) {
            return new ArrayList<>();
        }

        for (SuccessfulPaymentTrend trend : trends) {

            trend.setPaymentCountGrowth(
                    calculateGrowth(
                            trend.getSuccessfulPayments(),
                            trend.getPreviousSuccessfulPayments()
                    )
            );

            trend.setAmountGrowth(
                    calculateGrowth(
                            trend.getTotalAmountReceived(),
                            trend.getPreviousTotalAmountReceived()
                    )
            );
        }

        return trends;
    }


    // =========================================
    // SCREEN 2 - PAYMENT METHOD ANALYTICS
    // =========================================

    @Override
    public List<PaymentMethodAnalytics> getPaymentMethodAnalytics(
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate effectiveEndDate = endDate != null
                ? endDate
                : LocalDate.now();

        LocalDate effectiveStartDate = startDate != null
                ? startDate
                : effectiveEndDate.minusDays(29);

        validateDateRange(effectiveStartDate, effectiveEndDate);

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        List<PaymentMethodAnalytics> analytics =
                adminPaymentDao.getPaymentMethodAnalytics(
                        effectiveStartDate,
                        endExclusive
                );

        return analytics != null ? analytics : new ArrayList<>();
    }


    // =========================================
    // SCREEN 2 - RECENT SUCCESSFUL PAYMENTS
    // =========================================

    @Override
    public SuccessfulPaymentPageResponse getSuccessfulPayments(
            SuccessfulPaymentFilterRequest filterRequest) {

        if (filterRequest == null) {
            filterRequest = new SuccessfulPaymentFilterRequest();
        }

        validateDateRange(
                filterRequest.getStartDate(),
                filterRequest.getEndDate()
        );

        if (filterRequest.getPage() == null
                || filterRequest.getPage() < 0) {
            filterRequest.setPage(DEFAULT_PAGE);
        }

        if (filterRequest.getSize() == null
                || filterRequest.getSize() <= 0) {
            filterRequest.setSize(DEFAULT_SIZE);
        }

        if (filterRequest.getSize() > MAX_PAGE_SIZE) {
            filterRequest.setSize(MAX_PAGE_SIZE);
        }

        if (filterRequest.getSortBy() == null
                || !ALLOWED_SUCCESSFUL_PAYMENT_SORT_FIELDS.contains(
                        filterRequest.getSortBy())) {

            filterRequest.setSortBy("paymentDate");
        }

        if (filterRequest.getSortDirection() == null
                || (!"ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                && !"DESC".equalsIgnoreCase(filterRequest.getSortDirection()))) {

            filterRequest.setSortDirection("DESC");

        } else {
            filterRequest.setSortDirection(
                    filterRequest.getSortDirection().toUpperCase(Locale.ROOT)
            );
        }

        LocalDate endExclusive =
                filterRequest.getEndDate() != null
                        ? filterRequest.getEndDate().plusDays(1)
                        : null;

        List<SuccessfulPayment> payments =
                adminPaymentDao.getSuccessfulPayments(
                        filterRequest,
                        endExclusive
                );

        Long totalRecords =
                adminPaymentDao.getSuccessfulPaymentCount(
                        filterRequest,
                        endExclusive
                );

        if (payments == null) {
            payments = new ArrayList<>();
        }

        if (totalRecords == null) {
            totalRecords = 0L;
        }

        int totalPages = (int) Math.ceil(
                (double) totalRecords / filterRequest.getSize()
        );

        SuccessfulPaymentPageResponse response =
                new SuccessfulPaymentPageResponse();

        response.setPayments(payments);
        response.setTotalRecords(totalRecords);
        response.setCurrentPage(filterRequest.getPage());
        response.setPageSize(filterRequest.getSize());
        response.setTotalPages(totalPages);

        return response;
    }


    // =========================================
    // SCREEN 1 - DAILY TRANSACTION TRENDS
    // =========================================

    @Override
    public List<TransactionTrend> getTransactionTrends(
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate effectiveEndDate = endDate != null
                ? endDate
                : LocalDate.now();

        LocalDate effectiveStartDate = startDate != null
                ? startDate
                : effectiveEndDate.minusDays(13);

        validateDateRange(effectiveStartDate, effectiveEndDate);

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        List<TransactionTrend> databaseResults =
                adminPaymentDao.getTransactionTrends(
                        effectiveStartDate,
                        endExclusive
                );

        Map<LocalDate, TransactionTrend> trendMap =
                databaseResults.stream()
                        .collect(Collectors.toMap(
                                TransactionTrend::getTransactionDate,
                                dto -> dto
                        ));

        List<TransactionTrend> completeTrends = new ArrayList<>();

        LocalDate currentDate = effectiveStartDate;

        while (!currentDate.isAfter(effectiveEndDate)) {

            TransactionTrend trend = trendMap.get(currentDate);

            if (trend == null) {

                trend = new TransactionTrend();

                trend.setTransactionDate(currentDate);
                trend.setTotalTransactions(0L);
                trend.setSuccessfulTransactions(0L);
                trend.setSuccessfulVolume(BigDecimal.ZERO);
            }

            completeTrends.add(trend);

            currentDate = currentDate.plusDays(1);
        }

        return completeTrends;
    }


    // =========================================
    // SCREEN 1 - TRANSACTION LIST
    // =========================================

    @Override
    public TransactionPageResponse getTransactions(
            PaymentFilterRequest filterRequest) {

        PaymentFilterRequest normalizedFilter =
                normalizeFilterRequest(filterRequest);

        LocalDate endExclusive =
                normalizedFilter.getEndDate() != null
                        ? normalizedFilter.getEndDate().plusDays(1)
                        : null;

        List<TransactionResponse> transactions =
                adminPaymentDao.getTransactions(
                        normalizedFilter,
                        endExclusive
                );

        Long totalRecords =
                adminPaymentDao.getTransactionCount(
                        normalizedFilter,
                        endExclusive
                );

        if (transactions == null) {
            transactions = new ArrayList<>();
        }

        if (totalRecords == null) {
            totalRecords = 0L;
        }

        int totalPages = (int) Math.ceil(
                (double) totalRecords / normalizedFilter.getSize()
        );

        TransactionPageResponse response =
                new TransactionPageResponse();

        response.setTransactions(transactions);
        response.setTotalRecords(totalRecords);
        response.setCurrentPage(normalizedFilter.getPage());
        response.setPageSize(normalizedFilter.getSize());
        response.setTotalPages(totalPages);

        return response;
    }


    // =========================================
    // SCREEN 1 - TRANSACTION COUNT
    // =========================================

    @Override
    public Long getTransactionCount(
            PaymentFilterRequest filterRequest) {

        PaymentFilterRequest normalizedFilter =
                normalizeFilterRequest(filterRequest);

        LocalDate endExclusive =
                normalizedFilter.getEndDate() != null
                        ? normalizedFilter.getEndDate().plusDays(1)
                        : null;

        Long count = adminPaymentDao.getTransactionCount(
                normalizedFilter,
                endExclusive
        );

        return count != null ? count : 0L;
    }


    // =========================================
    // COMMON DATE VALIDATION
    // =========================================

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }


    // =========================================
    // CALCULATION METHODS
    // =========================================

    private BigDecimal calculatePercentage(
            Long successful,
            Long total) {

        if (successful == null || total == null || total == 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(successful)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(total),
                        2,
                        RoundingMode.HALF_UP
                );
    }


    private BigDecimal calculateGrowth(
            BigDecimal current,
            BigDecimal previous) {

        if (current == null
                || previous == null
                || previous.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }


    private BigDecimal calculateGrowth(
            Long current,
            Long previous) {

        if (current == null || previous == null || previous == 0) {
            return null;
        }

        return BigDecimal.valueOf(current - previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(previous),
                        2,
                        RoundingMode.HALF_UP
                );
    }


    // =========================================
    // TRANSACTION FILTER NORMALIZATION
    // =========================================

    private PaymentFilterRequest normalizeFilterRequest(
            PaymentFilterRequest filterRequest) {

        if (filterRequest == null) {
            filterRequest = new PaymentFilterRequest();
        }

        validateDateRange(
                filterRequest.getStartDate(),
                filterRequest.getEndDate()
        );

        if (filterRequest.getSearch() != null) {

            String search = filterRequest.getSearch().trim();

            filterRequest.setSearch(
                    search.isEmpty() ? null : search
            );
        }

        if (filterRequest.getPaymentStatus() != null) {

            String status = filterRequest.getPaymentStatus().trim();

            filterRequest.setPaymentStatus(
                    status.isEmpty()
                            ? null
                            : status.toUpperCase(Locale.ROOT)
            );
        }

        // Updated: use paymentType instead of gateway and method filters
        if (filterRequest.getPaymentType() != null) {

            String paymentType = filterRequest.getPaymentType().trim();

            filterRequest.setPaymentType(
                    paymentType.isEmpty()
                            ? null
                            : paymentType.toUpperCase(Locale.ROOT)
            );
        }

        if (filterRequest.getPage() == null
                || filterRequest.getPage() < 0) {

            filterRequest.setPage(DEFAULT_PAGE);
        }

        if (filterRequest.getSize() == null
                || filterRequest.getSize() <= 0) {

            filterRequest.setSize(DEFAULT_SIZE);
        }

        if (filterRequest.getSize() > MAX_PAGE_SIZE) {
            filterRequest.setSize(MAX_PAGE_SIZE);
        }

        if (filterRequest.getSortBy() == null
                || !ALLOWED_SORT_FIELDS.contains(filterRequest.getSortBy())) {

            filterRequest.setSortBy("paymentDate");
        }

        if (filterRequest.getSortDirection() == null
                || (!"ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                && !"DESC".equalsIgnoreCase(filterRequest.getSortDirection()))) {

            filterRequest.setSortDirection("DESC");

        } else {

            filterRequest.setSortDirection(
                    filterRequest.getSortDirection().toUpperCase(Locale.ROOT)
            );
        }

        return filterRequest;
    }


    // =========================================
    // SCREEN 2 - SUCCESSFUL PAYMENT CSV EXPORT
    // =========================================

    @Override
    public byte[] exportSuccessfulPaymentsCsv(
            SuccessfulPaymentFilterRequest filterRequest) {

        if (filterRequest == null) {
            filterRequest = new SuccessfulPaymentFilterRequest();
        }

        validateDateRange(
                filterRequest.getStartDate(),
                filterRequest.getEndDate()
        );

        if (filterRequest.getSortBy() == null
                || !ALLOWED_SUCCESSFUL_PAYMENT_SORT_FIELDS.contains(
                        filterRequest.getSortBy())) {

            filterRequest.setSortBy("paymentDate");
        }

        if (filterRequest.getSortDirection() == null
                || (!"ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                && !"DESC".equalsIgnoreCase(filterRequest.getSortDirection()))) {

            filterRequest.setSortDirection("DESC");

        } else {
            filterRequest.setSortDirection(
                    filterRequest.getSortDirection().toUpperCase(Locale.ROOT)
            );
        }

        LocalDate endExclusive =
                filterRequest.getEndDate() != null
                        ? filterRequest.getEndDate().plusDays(1)
                        : null;

        List<SuccessfulPayment> payments =
                adminPaymentDao.getSuccessfulPaymentsForExport(
                        filterRequest,
                        endExclusive
                );

        StringBuilder csv = new StringBuilder();

        csv.append("Payment Date,Transaction ID,Order ID,")
                .append("Customer Name,Payment Method,Amount,Status\n");

        for (SuccessfulPayment payment : payments) {

            csv.append(escapeCsv(payment.getPaymentDate()))
                    .append(",")
                    .append(escapeCsv(payment.getTransactionId()))
                    .append(",")
                    .append(escapeCsv(payment.getOrderId()))
                    .append(",")
                    .append(escapeCsv(payment.getCustomerName()))
                    .append(",")
                    .append(escapeCsv(payment.getPaymentType()))
                    .append(",")
                    .append(escapeCsv(payment.getAmount()))
                    .append(",")
                    .append(escapeCsv(payment.getPaymentStatus()))
                    .append("\n");
        }

        return ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
    }


    // =========================================
    // CSV VALUE FORMATTING AND ESCAPING
    // =========================================

    private String escapeCsv(Object value) {

        if (value == null) {
            return "";
        }

        String text = value.toString();

        text = text.replace("\"", "\"\"");

        if (text.contains(",")
                || text.contains("\"")
                || text.contains("\n")
                || text.contains("\r")) {

            return "\"" + text + "\"";
        }

        return text;
    }


    // =========================================
    // SCREEN 3 - FAILED PAYMENT SUMMARY
    // =========================================

    @Override
    public FailedPaymentSummary getFailedPaymentSummary() {

        FailedPaymentSummary summary =
                adminPaymentDao.getFailedPaymentSummary();

        if (summary == null) {
            return new FailedPaymentSummary();
        }

        summary.setFailedAttemptsGrowth(
                calculateGrowth(
                        summary.getTotalFailedAttempts(),
                        summary.getPreviousFailedAttempts()
                )
        );

        if (summary.getFailedPaymentRate() != null
                && summary.getPreviousFailedPaymentRate() != null) {

            summary.setFailedPaymentRateChange(
                    summary.getFailedPaymentRate()
                            .subtract(summary.getPreviousFailedPaymentRate())
                            .setScale(2, RoundingMode.HALF_UP)
            );

        } else {
            summary.setFailedPaymentRateChange(null);
        }

        summary.setRevenueAtRiskGrowth(
                calculateGrowth(
                        summary.getRevenueAtRisk(),
                        summary.getPreviousRevenueAtRisk()
                )
        );

        if (summary.getRecoveryByRetryPercentage() != null
                && summary.getPreviousRecoveryPercentage() != null) {

            summary.setRecoveryRateChange(
                    summary.getRecoveryByRetryPercentage()
                            .subtract(summary.getPreviousRecoveryPercentage())
                            .setScale(2, RoundingMode.HALF_UP)
            );

        } else {
            summary.setRecoveryRateChange(null);
        }

        return summary;
    }


    // =========================================
    // SCREEN 3 - TOP ERROR CODES
    // =========================================

    @Override
    public List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate effectiveEndDate = endDate != null
                ? endDate
                : LocalDate.now();

        LocalDate effectiveStartDate = startDate != null
                ? startDate
                : effectiveEndDate.minusDays(29);

        validateDateRange(effectiveStartDate, effectiveEndDate);

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        List<FailedPaymentError> errors =
                adminPaymentDao.getFailedPaymentErrors(
                        effectiveStartDate,
                        endExclusive
                );

        return errors != null ? errors : new ArrayList<>();
    }


    // =========================================
    // SCREEN 3 - FAILED PAYMENT INSIGHTS
    // =========================================

    @Override
    public FailedPaymentInsights getFailedPaymentInsights(
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate effectiveEndDate = endDate != null
                ? endDate
                : LocalDate.now();

        LocalDate effectiveStartDate = startDate != null
                ? startDate
                : effectiveEndDate.minusDays(29);

        validateDateRange(effectiveStartDate, effectiveEndDate);

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        FailedPaymentInsights response =
                adminPaymentDao.getFailedPaymentInsights(
                        effectiveStartDate,
                        endExclusive
                );

        if (response == null) {
            response = new FailedPaymentInsights();
        }

        List<FailedPaymentError> errorStatistics =
                adminPaymentDao.getFailedPaymentErrors(
                        effectiveStartDate,
                        endExclusive
                );

        if (errorStatistics == null) {
            errorStatistics = new ArrayList<>();
        }

        response.setErrorCodeStatistics(errorStatistics);

        if (!errorStatistics.isEmpty()) {

            FailedPaymentError topError = errorStatistics.get(0);

            response.setMostFrequentErrorCode(topError.getErrorCode());
            response.setMostFrequentErrorDescription(
                    topError.getErrorDescription()
            );
            response.setMostFrequentErrorCount(
                    topError.getOccurrenceCount()
            );
            response.setMostFrequentErrorPercentage(
                    topError.getPercentage()
            );
        }

        return response;
    }


    // =========================================
    // SCREEN 3 - RECENT FAILED PAYMENTS
    // =========================================

    @Override
    public FailedPaymentPageResponse getFailedPayments(
            FailedPaymentFilterRequest filterRequest) {

        if (filterRequest == null) {
            filterRequest = new FailedPaymentFilterRequest();
        }

        validateDateRange(
                filterRequest.getStartDate(),
                filterRequest.getEndDate()
        );

        LocalDate effectiveEndDate = filterRequest.getEndDate() != null
                ? filterRequest.getEndDate()
                : LocalDate.now();

        LocalDate effectiveStartDate = filterRequest.getStartDate() != null
                ? filterRequest.getStartDate()
                : effectiveEndDate.minusDays(29);

        if (filterRequest.getPage() == null
                || filterRequest.getPage() < 0) {

            filterRequest.setPage(DEFAULT_PAGE);
        }

        if (filterRequest.getSize() == null
                || filterRequest.getSize() <= 0) {

            filterRequest.setSize(DEFAULT_SIZE);
        }

        if (filterRequest.getSize() > MAX_PAGE_SIZE) {
            filterRequest.setSize(MAX_PAGE_SIZE);
        }

        if (filterRequest.getSortBy() == null
                || !ALLOWED_FAILED_PAYMENT_SORT_FIELDS.contains(
                        filterRequest.getSortBy())) {

            filterRequest.setSortBy("paymentDate");
        }

        if (filterRequest.getSortDirection() == null
                || (!"ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                && !"DESC".equalsIgnoreCase(filterRequest.getSortDirection()))) {

            filterRequest.setSortDirection("DESC");

        } else {
            filterRequest.setSortDirection(
                    filterRequest.getSortDirection().toUpperCase(Locale.ROOT)
            );
        }

        String errorCode = filterRequest.getErrorCode();

        if (errorCode != null) {
            errorCode = errorCode.trim();
            errorCode = errorCode.isEmpty() ? null : errorCode;
        }

        // Updated: use paymentType instead of paymentMethod
        String paymentType = filterRequest.getPaymentType();

        if (paymentType != null) {
            paymentType = paymentType.trim();
            paymentType = paymentType.isEmpty() ? null : paymentType;
        }

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        int offset = Math.multiplyExact(
                filterRequest.getPage(),
                filterRequest.getSize()
        );

        List<FailedPayment> payments =
                adminPaymentDao.getFailedPayments(
                        effectiveStartDate,
                        endExclusive,
                        errorCode,
                        paymentType,
                        filterRequest.getSize(),
                        offset,
                        filterRequest.getSortBy(),
                        filterRequest.getSortDirection()
                );

        Long totalRecords =
                adminPaymentDao.getFailedPaymentsCount(
                        effectiveStartDate,
                        endExclusive,
                        errorCode,
                        paymentType
                );

        if (payments == null) {
            payments = new ArrayList<>();
        }

        if (totalRecords == null) {
            totalRecords = 0L;
        }

        int totalPages = (int) Math.ceil(
                (double) totalRecords / filterRequest.getSize()
        );

        FailedPaymentPageResponse response =
                new FailedPaymentPageResponse();

        response.setFailedPayments(payments);
        response.setTotalRecords(totalRecords);
        response.setCurrentPage(filterRequest.getPage());
        response.setPageSize(filterRequest.getSize());
        response.setTotalPages(totalPages);
        response.setHasNext(filterRequest.getPage() + 1 < totalPages);
        response.setHasPrevious(filterRequest.getPage() > 0);

        return response;
    }


    // =========================================
    // SCREEN 4 - FAILED PAYMENT RECOVERY
    // =========================================

    @Override
    public FailedPaymentRecoveryResponse getFailedPaymentRecovery() {

        FailedPaymentRecoveryResponse response =
                adminPaymentDao.getFailedPaymentRecovery();

        if (response == null) {
            response = new FailedPaymentRecoveryResponse();
        }

        List<FailedPaymentRecoveryRecord> recoveryRecords =
                adminPaymentDao.getFailedPaymentRecoveryRecords();

        if (recoveryRecords == null) {
            recoveryRecords = new ArrayList<>();
        }

        response.setRecoveryRecords(recoveryRecords);

        return response;
    }


    // =========================================
    // SCREEN 3 - FAILED PAYMENT CSV EXPORT
    // =========================================

    @Override
    public byte[] exportFailedPaymentsCsv(
            FailedPaymentFilterRequest filterRequest) {

        if (filterRequest == null) {
            filterRequest = new FailedPaymentFilterRequest();
        }

        validateDateRange(
                filterRequest.getStartDate(),
                filterRequest.getEndDate()
        );

        LocalDate effectiveEndDate = filterRequest.getEndDate() != null
                ? filterRequest.getEndDate()
                : LocalDate.now();

        LocalDate effectiveStartDate = filterRequest.getStartDate() != null
                ? filterRequest.getStartDate()
                : effectiveEndDate.minusDays(29);

        if (filterRequest.getSortBy() == null
                || !ALLOWED_FAILED_PAYMENT_SORT_FIELDS.contains(
                        filterRequest.getSortBy())) {

            filterRequest.setSortBy("paymentDate");
        }

        if (filterRequest.getSortDirection() == null
                || (!"ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                && !"DESC".equalsIgnoreCase(filterRequest.getSortDirection()))) {

            filterRequest.setSortDirection("DESC");

        } else {
            filterRequest.setSortDirection(
                    filterRequest.getSortDirection().toUpperCase(Locale.ROOT)
            );
        }

        if (filterRequest.getErrorCode() != null) {

            String errorCode = filterRequest.getErrorCode().trim();

            filterRequest.setErrorCode(
                    errorCode.isEmpty() ? null : errorCode
            );
        }

        // Updated: use paymentType instead of paymentMethod
        if (filterRequest.getPaymentType() != null) {

            String paymentType = filterRequest.getPaymentType().trim();

            filterRequest.setPaymentType(
                    paymentType.isEmpty() ? null : paymentType
            );
        }

        LocalDate endExclusive = effectiveEndDate.plusDays(1);

        List<FailedPayment> payments =
                adminPaymentDao.getFailedPaymentsForExport(
                        filterRequest,
                        endExclusive
                );

        if (payments == null) {
            payments = new ArrayList<>();
        }

        StringBuilder csv = new StringBuilder();

        csv.append("Payment Date,Transaction ID,Order ID,")
                .append("Customer Name,Payment Method,Amount,")
                .append("Status,Error Code,Error Description,")
                .append("Recoverable,Recommended Next Step\n");

        for (FailedPayment payment : payments) {

            csv.append(escapeCsv(payment.getPaymentDate()))
                    .append(",")
                    .append(escapeCsv(payment.getTransactionId()))
                    .append(",")
                    .append(escapeCsv(payment.getOrderId()))
                    .append(",")
                    .append(escapeCsv(payment.getCustomerName()))
                    .append(",")
                    .append(escapeCsv(payment.getPaymentType()))
                    .append(",")
                    .append(escapeCsv(payment.getAmount()))
                    .append(",")
                    .append(escapeCsv(payment.getPaymentStatus()))
                    .append(",")
                    .append(escapeCsv(payment.getErrorCode()))
                    .append(",")
                    .append(escapeCsv(payment.getErrorDescription()))
                    .append(",")
                    .append(escapeCsv(payment.getRecoverable()))
                    .append(",")
                    .append(escapeCsv(payment.getRecommendedNextStep()))
                    .append("\n");
        }

        return ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
    }
}