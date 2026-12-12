package app.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FailedPaymentError {

    private String errorCode;

    private String errorDescription;

    private Long occurrenceCount;

    private BigDecimal percentage;
}