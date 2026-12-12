package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FailedPaymentTrend {
	private LocalDate paymentDate;
	private long failedCount;
	public LocalDate getPaymentDate() {
		return paymentDate;
	}
	public void setPaymentDate(LocalDate paymentDate) {
		this.paymentDate = paymentDate;
	}
	public long getFailedCount() {
		return failedCount;
	}
	public void setFailedCount(long failedCount) {
		this.failedCount = failedCount;
	}
	public BigDecimal getFailedAmount() {
		return failedAmount;
	}
	public void setFailedAmount(BigDecimal failedAmount) {
		this.failedAmount = failedAmount;
	}
	private BigDecimal failedAmount;

}
