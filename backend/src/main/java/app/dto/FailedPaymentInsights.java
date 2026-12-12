package app.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class FailedPaymentInsights {

    private String mostFrequentErrorCode;
    private String mostFrequentErrorDescription;
    private Long mostFrequentErrorCount;
    private BigDecimal mostFrequentErrorPercentage;

    private Long recoverableFailureCount;
    private Long nonRecoverableFailureCount;

    private BigDecimal recoverableFailurePercentage;
    private BigDecimal nonRecoverableFailurePercentage;

    private Long retryOpportunities;

    private List<FailedPaymentError> errorCodeStatistics;
}