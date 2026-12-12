package app.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionSummary {

    // OVERALL TRANSACTION SUMMARY

    private Long totalTransactions;

    private Long successfulTransactions;

    private Long failedTransactions;

    private Long pendingTransactions;

    private BigDecimal totalTransactionVolume;

    private BigDecimal averageTicketAmount;

    // CURRENT AND PREVIOUS TRANSACTION COUNTS

    private Long currentTransactions;

    private Long previousTransactions;

    // SUCCESSFUL PAYMENT COUNTS

    private Long currentSuccessful;

    private Long previousSuccessful;

    // SUCCESSFUL TRANSACTION VOLUME

    private BigDecimal currentVolume;

    private BigDecimal previousVolume;

    // AVERAGE SUCCESSFUL TRANSACTION AMOUNT

    private BigDecimal currentAverageTicket;

    private BigDecimal previousAverageTicket;

    // DASHBOARD SUCCESS RATE

    private BigDecimal currentSuccessRate;

    private BigDecimal previousSuccessRate;

    // GROWTH AND COMPARISON METRICS

    private BigDecimal transactionVolumeChange;

    private BigDecimal paymentAttemptsChange;

    private BigDecimal successRateChange;

    private BigDecimal averageTicketChange;
}