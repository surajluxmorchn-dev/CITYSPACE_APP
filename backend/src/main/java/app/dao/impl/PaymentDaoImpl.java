package app.dao.impl;

import java.util.ResourceBundle;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import org.springframework.transaction.annotation.Transactional;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import app.dao.PaymentDao;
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
import app.mapper.FailedPaymentRowMapper;
import app.mapper.TransactionRowMapper;
import app.mapper.SuccessfulPaymentRowMapper;

@Repository
public class PaymentDaoImpl implements PaymentDao {

    private final JdbcTemplate jdbcTemplate;

    private final ResourceBundle sqlQueries =
            ResourceBundle.getBundle("sql");

    public PaymentDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public TransactionSummary getTransactionSummary() {

        String sql = sqlQueries.getString("payment.transactions.summary");

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            TransactionSummary summary = new TransactionSummary();

            summary.setTotalTransactions(rs.getLong("total_transactions"));
            summary.setSuccessfulTransactions(
                    rs.getLong("successful_transactions"));
            summary.setFailedTransactions(
                    rs.getLong("failed_transactions"));
            summary.setPendingTransactions(
                    rs.getLong("pending_transactions"));

            summary.setTotalTransactionVolume(
                    rs.getBigDecimal("total_transaction_volume"));

            summary.setAverageTicketAmount(
                    rs.getBigDecimal("average_ticket_amount"));

            return summary;
        });
    }
    @Override
    public List<TransactionTrend> getTransactionTrends(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        String sql = sqlQueries.getString(
                "payment.transactions.trends"
        );

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    TransactionTrend trend =
                            new TransactionTrend();

                    trend.setTransactionDate(
                            rs.getObject(
                                    "transaction_date",
                                    LocalDate.class
                            )
                    );

                    trend.setTotalTransactions(
                            rs.getLong("transaction_count")
                    );

                    trend.setSuccessfulTransactions(
                            rs.getLong("successful_count")
                    );

                    trend.setSuccessfulVolume(
                            rs.getBigDecimal("transaction_volume")
                    );

                    return trend;
                },
                java.sql.Date.valueOf(startDate),
                java.sql.Date.valueOf(endDate)
        );
    }
    @Override
    public List<GatewayAnalytics> getGatewayAnalytics() {

        String sql = sqlQueries.getString(
                "payment.transactions.gateways"
        );

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            GatewayAnalytics gateway =
                    new GatewayAnalytics();

            gateway.setPaymentGateway(
                    rs.getString("gateway")
            );

            gateway.setTransactionCount(
                    rs.getLong("transaction_count")
            );

            gateway.setTotalAmount(
                    rs.getBigDecimal("total_amount")
            );

            gateway.setPercentage(
                    rs.getBigDecimal("percentage")
            );

            return gateway;
        });
    }
    public List<TransactionLogDTO> getTransactions(
            String search,
            String status,
            String gateway,
            String paymentMethod,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        String sql = sqlQueries.getString("payment.transactions.list");

        Map<String, String> sortColumns = Map.of(
                "transactionDate", "created_at",
                "amount", "amount",
                "customerName", "customer_name",
                "status", "status"
        );

        String sortColumn = sortColumns.getOrDefault(sortBy == null ? "" : sortBy, "created_at");
        String direction = "asc".equalsIgnoreCase(sortDirection) ? "ASC" : "DESC";

        sql = sql.replace(
                "LIMIT ? OFFSET ?",
                "ORDER BY " + sortColumn + " " + direction + " LIMIT ? OFFSET ?"
        );

        int offset = offset(page, size);

        return jdbcTemplate.query(
                sql,
                new TransactionRowMapper(),
                search, search, search, search,
                status, status,
                gateway, gateway,
                paymentMethod, paymentMethod,
                startDate == null ? null : Date.valueOf(startDate),
                startDate == null ? null : Date.valueOf(startDate),
                endDate == null ? null : Date.valueOf(endDate),
                endDate == null ? null : Date.valueOf(endDate),
                size, offset
        );
    }
    public long getTransactionCount(
            String search,
            String status,
            String gateway,
            String paymentMethod,
            LocalDate startDate,
            LocalDate endDate) {

        String sql = sqlQueries.getString("payment.transactions.list.count");

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                search, search, search, search,
                status, status,
                gateway, gateway,
                paymentMethod, paymentMethod,
                startDate == null ? null : Date.valueOf(startDate),
                		startDate == null ? null : Date.valueOf(startDate),
                		endDate == null ? null : Date.valueOf(endDate),
                		endDate == null ? null : Date.valueOf(endDate)
        );
    }
    @Override
    public SuccessfulPaymentSummary getSuccessfulPaymentSummary() {

        String sql = sqlQueries.getString(
                "payment.successful.summary"
        );

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> {

                    SuccessfulPaymentSummary summary =
                            new SuccessfulPaymentSummary();

                    summary.setTotalSuccessfulPayments(
                            rs.getLong("total_successful_payments")
                    );

                    summary.setTotalAmountReceived(
                            rs.getBigDecimal("total_amount_received")
                    );

                    summary.setAveragePaymentAmount(
                            rs.getBigDecimal("average_payment_amount")
                    );

                    summary.setSuccessRate(
                            rs.getBigDecimal("payment_success_rate")
                    );

                    return summary;
                }
        );
    }
    public BigDecimal getSuccessfulPaymentGrowthPercentage() {

        String sql = sqlQueries.getString(
                "payment.successful.previous-period-growth");

        Map<String, Object> result = jdbcTemplate.queryForMap(sql);

        Object growth = result.get("growth_percentage");
        return growth == null ? null : number(growth);
    }
    
    @Override
    public List<SuccessfulPaymentTrend> getSuccessfulPaymentTrends(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        String sql = sqlQueries.getString(
                "payment.successful.trends"
        );

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    SuccessfulPaymentTrend trend =
                            new SuccessfulPaymentTrend();

                    LocalDate paymentDate = rs.getObject(
                            "payment_date",
                            LocalDate.class
                    );

                    trend.setPeriod(
                            paymentDate.toString()
                    );

                    trend.setPeriodStart(paymentDate);

                    trend.setPeriodEnd(paymentDate);

                    trend.setSuccessfulPayments(
                            rs.getLong("payment_count")
                    );

                    trend.setTotalAmountReceived(
                            rs.getBigDecimal("amount_received")
                    );

                    return trend;
                },
                Date.valueOf(startDate),
                Date.valueOf(endDate)
        );
    }
    
    public List<SuccessfulPaymentMethodDTO> getSuccessfulPaymentMethods() {

        String sql = sqlQueries.getString("payment.successful.methods");

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            SuccessfulPaymentMethodDTO method = new SuccessfulPaymentMethodDTO();

            method.setPaymentMethod(rs.getString("payment_method"));
            method.setPaymentCount(rs.getLong("payment_count"));
            method.setAmountReceived(rs.getBigDecimal("amount_received"));
            method.setPercentage(rs.getBigDecimal("percentage"));

            return method;
        });
    }
    
    public List<SuccessfulPaymentLogDTO> getSuccessfulPayments(int page, int size) {
        return getSuccessfulPayments(
                page, size, null, null, null, null, "paymentDate", "desc");
    }



public List<SuccessfulPaymentLogDTO> getSuccessfulPayments(
        int page,
        int size,
        String transactionId,
        String customerName,
        String paymentMethod,
        String gateway,
        String sortBy,
        String sortDirection) {

    String sql = sqlQueries.getString("payment.successful.list");

    // Allowed sorting columns
    Map<String, String> sortColumns = Map.of(
            "paymentDate", "created_at",
            "amount", "amount"
    );

    // Prevent arbitrary SQL column input
    String sortColumn = sortColumns.getOrDefault(sortBy == null ? "" : sortBy, "created_at");

    // Sorting direction
    String direction = "asc".equalsIgnoreCase(sortDirection)
            ? "ASC"
            : "DESC";

    // Replace default ORDER BY clause
    sql = sql.replace(
            "ORDER BY created_at DESC LIMIT ? OFFSET ?",
            "ORDER BY " + sortColumn + " " + direction + " LIMIT ? OFFSET ?"
    );

    int offset = offset(page, size);

    String transactionSearch =
            (transactionId == null || transactionId.isBlank())
                    ? null
                    : "%" + transactionId.trim() + "%";

    String customerSearch =
            (customerName == null || customerName.isBlank())
                    ? null
                    : "%" + customerName.trim() + "%";

    return jdbcTemplate.query(
            sql,
            new SuccessfulPaymentRowMapper(),
            transactionId, transactionSearch,
            customerName, customerSearch,
            paymentMethod, paymentMethod,
            gateway, gateway,
            size, offset
    );
}

    
    public long getSuccessfulPaymentCount(
            String transactionId,
            String customerName,
            String paymentMethod,
            String gateway) {

        String sql = sqlQueries.getString("payment.successful.list.count");

        String transactionSearch = (transactionId == null || transactionId.isBlank())
                ? null
                : "%" + transactionId.trim() + "%";

        String customerSearch = (customerName == null || customerName.isBlank())
                ? null
                : "%" + customerName.trim() + "%";

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                transactionId, transactionSearch,
                customerName, customerSearch,
                paymentMethod, paymentMethod,
                gateway, gateway
        );
    }
    

public List<SuccessfulPaymentLogDTO> getSuccessfulPaymentsForExport(
        String transactionId,
        String customerName,
        String paymentMethod,
        String gateway) {

    String sql = sqlQueries.getString("payment.successful.export");

    String transactionSearch =
            (transactionId == null || transactionId.isBlank())
                    ? null
                    : "%" + transactionId.trim() + "%";

    String customerSearch =
            (customerName == null || customerName.isBlank())
                    ? null
                    : "%" + customerName.trim() + "%";

    return jdbcTemplate.query(
            sql,
            new SuccessfulPaymentRowMapper(),
            transactionId, transactionSearch,
            customerName, customerSearch,
            paymentMethod, paymentMethod,
            gateway, gateway
    );
}

//                                       FAILED Payment 
    
    public FailedPaymentSummary getFailedPaymentSummary() {

        String sql = sqlQueries.getString("payment.failed.summary");

        FailedPaymentSummary summary = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            FailedPaymentSummary dto = new FailedPaymentSummary();

            dto.setTotalFailedPayments(rs.getLong("total_failed_payments"));
            dto.setTotalFailedAmount(rs.getBigDecimal("total_failed_amount"));
            dto.setAverageFailedAmount(rs.getBigDecimal("average_failed_amount"));
            dto.setFailureRate(rs.getBigDecimal("failure_rate"));
            dto.setRevenueAtRisk(rs.getBigDecimal("revenue_at_risk"));
            dto.setRecoveryByRetryPercentage(rs.getBigDecimal("recovery_by_retry_percentage"));

            return dto;
        });

        Map<String, Object> currentPeriod = jdbcTemplate.queryForMap(
                sqlQueries.getString("payment.failed.current-30-days"));
        Map<String, Object> previousPeriod = jdbcTemplate.queryForMap(
                sqlQueries.getString("payment.failed.previous-30-days"));

        long currentCount = number(currentPeriod.get("current_failed_payments")).longValue();
        long previousCount = number(previousPeriod.get("previous_failed_payments")).longValue();
        BigDecimal currentAmount = number(currentPeriod.get("current_failed_amount"));
        BigDecimal previousAmount = number(previousPeriod.get("previous_failed_amount"));

        summary.setTotalFailedAttempts(currentCount);
        summary.setPreviousFailedAttempts(previousCount);
        summary.setPrevious30DayFailedPayments(previousCount);
        summary.setPrevious30DayFailedAmount(previousAmount);
        BigDecimal countGrowth = growth(BigDecimal.valueOf(currentCount), BigDecimal.valueOf(previousCount));
        summary.setFailedAttemptsGrowth(countGrowth);
        summary.setFailedPaymentsChangePercentage(countGrowth);
        summary.setFailedAmountChangePercentage(growth(currentAmount, previousAmount));
        // Other period-specific rates remain null until matching SQL metrics are supplied.

        return summary;
    }
    
    

public List<FailedPaymentLogDTO> getFailedPayments(
        int page,
        int size,
        String transactionId,
        String customerName,
        String gateway,
        String paymentMethod,
        String startDate,
        String endDate,
        String sortBy,
        String sortDirection) {

    String sql = sqlQueries.getString("payment.failed.list");

    // Allowed sorting columns (SQL injection protection)
    String sortColumn;

    switch (sortBy == null ? "paymentDate" : sortBy) {
        case "transactionId":
            sortColumn = "transaction_id";
            break;
        case "customerName":
            sortColumn = "customer_name";
            break;
        case "amount":
            sortColumn = "amount";
            break;
        case "gateway":
            sortColumn = "gateway";
            break;
        case "paymentMethod":
            sortColumn = "payment_method";
            break;
        case "retryAttempt":
            sortColumn = "retry_attempt";
            break;
        case "status":
            sortColumn = "status";
            break;
        case "paymentDate":
        default:
            sortColumn = "created_at";
            break;
    }

    // Only ASC or DESC are allowed
    String direction = "asc".equalsIgnoreCase(sortDirection)
            ? "ASC"
            : "DESC";

    // Replace the existing hardcoded sorting
    sql = sql.replace(
            "ORDER BY created_at DESC",
            "ORDER BY " + sortColumn + " " + direction
    );

    int offset = offset(page, size);

    String transactionIdPattern = transactionId != null
            ? "%" + transactionId + "%"
            : null;

    String customerNamePattern = customerName != null
            ? "%" + customerName + "%"
            : null;

    return jdbcTemplate.query(
            sql,
            new FailedPaymentRowMapper(payment ->
                    getRecommendedNextStep(
                            payment.getGatewayErrorCode(),
                            payment.getGatewayErrorMessage(),
                            payment.getRetryAttempt()
                    )
            ),
            transactionId, transactionIdPattern,
            customerName, customerNamePattern,
            gateway, gateway,
            paymentMethod, paymentMethod,
            startDate, startDate,
            endDate, endDate,
            size, offset
    );
}

    
    public long getFailedPaymentCount(
            String transactionId,
            String customerName,
            String gateway,
            String paymentMethod,
            String startDate,
            String endDate) {

        String sql = sqlQueries.getString("payment.failed.list.count");

        String transactionIdPattern = transactionId != null
                ? "%" + transactionId + "%"
                : null;

        String customerNamePattern = customerName != null
                ? "%" + customerName + "%"
                : null;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                transactionId, transactionIdPattern,
                customerName, customerNamePattern,
                gateway, gateway,
                paymentMethod, paymentMethod,
                startDate, startDate,
                endDate, endDate
        );
    }
    
    public List<FailedPaymentTrend> getFailedPaymentTrends(
            LocalDate startDate,
            LocalDate endDate) {

        String sql = sqlQueries.getString("payment.failed.trends");

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    FailedPaymentTrend trend = new FailedPaymentTrend();

                    trend.setPaymentDate(
                            rs.getDate("payment_date").toLocalDate());

                    trend.setFailedCount(
                            rs.getLong("failed_count"));

                    trend.setFailedAmount(
                            rs.getBigDecimal("failed_amount"));

                    return trend;
                },
                startDate, startDate,
                endDate, endDate
        );
    }
    public List<FailedPaymentError> getFailedPaymentErrors(
            LocalDate startDate, LocalDate endDate) {

        return jdbcTemplate.query(
        		sqlQueries.getString("payment.failed.errors"),
                new Object[] {
                        startDate, startDate,
                        endDate, endDate,
                        startDate, startDate,
                        endDate, endDate
                },
                (rs, rowNum) -> {
                    FailedPaymentError dto = new FailedPaymentError();

                    dto.setErrorCode(rs.getString("error_code"));
                    dto.setErrorDescription(rs.getString("error_description"));
                    dto.setOccurrenceCount(rs.getLong("occurrence_count"));
                    dto.setPercentage(rs.getBigDecimal("percentage"));

                    return dto;
                }
        );
    }
    public List<FailedPaymentInsight> getFailedPaymentInsights() {

        String sql = sqlQueries.getString("payment.failed.insights");

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            FailedPaymentInsight dto = new FailedPaymentInsight();

            dto.setInsightType("FAILURE_PATTERN");

            dto.setTitle(rs.getString("gateway_error_code"));

            dto.setDescription(
                    rs.getString("gateway_error_message")
                    + " | Gateway: "
                    + rs.getString("gateway")
                    + " | Retry opportunities: "
                    + rs.getLong("retry_opportunity_count")
            );

            dto.setAffectedCount(rs.getLong("affected_count"));

            return dto;
        });
    }
    private String getRecommendedNextStep(
            String errorCode,
            String errorMessage,
            Integer retryAttempt) {

        if (retryAttempt != null && retryAttempt > 0) {
            return "Check previous retry attempts and investigate the failure before retrying again.";
        }

        if (errorCode == null && errorMessage == null) {
            return "Check the gateway response and investigate the payment failure.";
        }

        String error = ((errorCode != null ? errorCode : "") + " "
                + (errorMessage != null ? errorMessage : "")).toLowerCase(Locale.ROOT);

        if (error.contains("declined")) {
            return "Ask the customer to contact their bank or use another payment method.";
        }

        if (error.contains("timeout") || error.contains("timed out")) {
            return "Verify the payment status with the gateway before retrying to avoid duplicate charges.";
        }

        if (error.contains("insufficient")) {
            return "Ask the customer to check their account balance or use another payment method.";
        }

        if (error.contains("invalid")) {
            return "Verify the payment details and ask the customer to correct them.";
        }

        return "Review the gateway error details and verify the payment status before retrying.";
    }
    public FailedPaymentRecove getFailedPaymentRecovery() {

        String sql = sqlQueries.getString("payment.failed.recovery");

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            FailedPaymentRecove dto = new FailedPaymentRecove();

            dto.setTotalFailedOrders(rs.getLong("total_failed_orders"));
            dto.setRecoveredOrders(rs.getLong("recovered_orders"));
            dto.setUnsuccessfulOrders(rs.getLong("unsuccessful_orders"));
            dto.setRecoveredAmount(rs.getBigDecimal("recovered_amount"));

            return dto;
        });
    }
    public String exportFailedPaymentsCsv(
            String transactionId,
            String customerName,
            String gateway,
            String paymentMethod,
            String startDate,
            String endDate) {

        String sql = sqlQueries.getString("payment.failed.export");

        String transactionIdPattern = transactionId != null
                ? "%" + transactionId + "%"
                : null;

        String customerNamePattern = customerName != null
                ? "%" + customerName + "%"
                : null;

        List<FailedPaymentLogDTO> payments = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    FailedPaymentLogDTO payment = new FailedPaymentLogDTO();

                    payment.setTransactionId(rs.getString("transaction_id"));
                    payment.setOrderId(rs.getString("order_id"));
                    payment.setCustomerName(rs.getString("customer_name"));
                    payment.setCustomerEmail(rs.getString("customer_email"));
                    payment.setGateway(rs.getString("gateway"));
                    payment.setPaymentMethod(rs.getString("payment_method"));
                    payment.setAmount(rs.getBigDecimal("amount"));
                    payment.setCurrency(rs.getString("currency"));
                    payment.setStatus(rs.getString("status"));
                    payment.setGatewayErrorCode(rs.getString("gateway_error_code"));
                    payment.setGatewayErrorMessage(rs.getString("gateway_error_message"));
                    payment.setRetryAttempt(rs.getInt("retry_attempt"));

                    payment.setRecommendedNextStep(
                            getRecommendedNextStep(
                                    rs.getString("gateway_error_code"),
                                    rs.getString("gateway_error_message"),
                                    rs.getInt("retry_attempt")
                            )
                    );

                    payment.setPaymentDate(
                            rs.getTimestamp("created_at") == null ? null : rs.getTimestamp("created_at").toLocalDateTime());

                    return payment;
                },
                transactionId, transactionIdPattern,
                customerName, customerNamePattern,
                gateway, gateway,
                paymentMethod, paymentMethod,
                startDate, startDate,
                endDate, endDate
        );

        StringBuilder csv = new StringBuilder();

        csv.append("Transaction ID,Order ID,Customer Name,Customer Email,Gateway,")
           .append("Payment Method,Amount,Currency,Status,Error Code,Error Message,")
           .append("Retry Attempt,Payment Date,Recommended Next Step\n");

        for (FailedPaymentLogDTO payment : payments) {

            csv.append(csvEscape(payment.getTransactionId())).append(",");
            csv.append(csvEscape(payment.getOrderId())).append(",");
            csv.append(csvEscape(payment.getCustomerName())).append(",");
            csv.append(csvEscape(payment.getCustomerEmail())).append(",");
            csv.append(csvEscape(payment.getGateway())).append(",");
            csv.append(csvEscape(payment.getPaymentMethod())).append(",");
            csv.append(csvEscape(payment.getAmount())).append(",");
            csv.append(csvEscape(payment.getCurrency())).append(",");
            csv.append(csvEscape(payment.getStatus())).append(",");
            csv.append(csvEscape(payment.getGatewayErrorCode())).append(",");
            csv.append(csvEscape(payment.getGatewayErrorMessage())).append(",");
            csv.append(csvEscape(payment.getRetryAttempt())).append(",");
            csv.append(csvEscape(payment.getPaymentDate())).append(",");
            csv.append(csvEscape(payment.getRecommendedNextStep())).append("\n");
        }

        return csv.toString();
    }
    private String csvEscape(Object value) {

        if (value == null) {
            return "";
        }

        String text = String.valueOf(value);

        if (value instanceof String && (text.startsWith("\t") || text.startsWith("\r")
                || text.startsWith("\n") || text.stripLeading().matches("(?s)^[=+@-].*"))) {
            text = "'" + text;
        }
        text = text.replace("\"", "\"\"");

        return "\"" + text + "\"";
    }

    @Override
    @Transactional
    public void savePayment(String paymentId, String bookingId,
            BigDecimal bookingAmount, BigDecimal gstPercentage,
            BigDecimal gstAmount, BigDecimal convenienceFee, BigDecimal totalAmount,
            String paymentMethod, String paymentStatus, String transactionId) {

        int updated = jdbcTemplate.update(sqlQueries.getString("payment.record.insert"),
                paymentId, bookingId, bookingAmount, gstPercentage, gstAmount,
                convenienceFee, totalAmount, paymentMethod, paymentStatus, transactionId);
        if (updated != 1) {
            throw new IllegalStateException("Payment could not be saved");
        }
    }

    @Override
    @Transactional
    public void updatePayment(String paymentId, String bookingId,
            String paymentStatus, String transactionId) {

        int updated = jdbcTemplate.update(sqlQueries.getString("payment.record.update"),
                paymentStatus, transactionId, paymentId, bookingId);
        if (updated != 1) {
            throw new IllegalStateException("Payment update failed or matched an unexpected number of rows");
        }
    }

    private static int offset(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid page or size (1-100)");
        }
        try {
            return Math.multiplyExact(page, size);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Page offset is too large", ex);
        }
    }

    private static BigDecimal number(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }

    private static BigDecimal growth(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return current.signum() == 0 ? BigDecimal.ZERO : null;
        }
        return current.subtract(previous).multiply(BigDecimal.valueOf(100))
                .divide(previous, 2, RoundingMode.HALF_UP);
    }
}
