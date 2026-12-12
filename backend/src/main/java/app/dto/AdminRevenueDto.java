package app.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AdminRevenueDto {

    private String period;

    private BigDecimal financialEarnings;

    private BigDecimal refunds;

    private String conversionRate;

	public String getPeriod() {
		return period;
	}

	public void setPeriod(String period) {
		this.period = period;
	}

	public BigDecimal getFinancialEarnings() {
		return financialEarnings;
	}

	public void setFinancialEarnings(BigDecimal financialEarnings) {
		this.financialEarnings = financialEarnings;
	}

	public BigDecimal getRefunds() {
		return refunds;
	}

	public void setRefunds(BigDecimal refunds) {
		this.refunds = refunds;
	}

	public String getConversionRate() {
		return conversionRate;
	}

	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}
    
    
    
}