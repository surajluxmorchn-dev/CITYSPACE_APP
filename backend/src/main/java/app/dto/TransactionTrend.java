package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionTrend {

    private LocalDate transactionDate;

    private Long totalTransactions;

    private Long successfulTransactions;

    private BigDecimal successfulVolume;
}