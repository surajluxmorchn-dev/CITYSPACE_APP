package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Function;

import org.springframework.jdbc.core.RowMapper;

import app.dto.FailedPaymentLogDTO;

public class FailedPaymentRowMapper implements RowMapper<FailedPaymentLogDTO> {

    private final Function<FailedPaymentLogDTO, String> nextStepFunction;

    public FailedPaymentRowMapper(
            Function<FailedPaymentLogDTO, String> nextStepFunction) {
        this.nextStepFunction = nextStepFunction;
    }

    @Override
    public FailedPaymentLogDTO mapRow(ResultSet rs, int rowNum)
            throws SQLException {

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

        payment.setPaymentDate(
                rs.getTimestamp("created_at").toLocalDateTime()
        );

        payment.setRecommendedNextStep(nextStepFunction.apply(payment));

        return payment;
    }
}
