package app.dto;

import java.math.BigDecimal;

public class SalesSummaryResponse {
	private KpiMetric<BigDecimal> totalSalesInr;
	private KpiMetric<Long> itemsSold;
	private KpiMetric<BigDecimal> averageOrderValueInr;
	private KpiMetric<BigDecimal> promotionDrivenSalesInr;
	private long paidBookings;

	public KpiMetric<BigDecimal> getTotalSalesInr() {
		return totalSalesInr;
	}

	public void setTotalSalesInr(KpiMetric<BigDecimal> totalSalesInr) {
		this.totalSalesInr = totalSalesInr;
	}

	public KpiMetric<Long> getItemsSold() {
		return itemsSold;
	}

	public void setItemsSold(KpiMetric<Long> itemsSold) {
		this.itemsSold = itemsSold;
	}

	public KpiMetric<BigDecimal> getAverageOrderValueInr() {
		return averageOrderValueInr;
	}

	public void setAverageOrderValueInr(KpiMetric<BigDecimal> averageOrderValueInr) {
		this.averageOrderValueInr = averageOrderValueInr;
	}

	public KpiMetric<BigDecimal> getPromotionDrivenSalesInr() {
		return promotionDrivenSalesInr;
	}

	public void setPromotionDrivenSalesInr(KpiMetric<BigDecimal> promotionDrivenSalesInr) {
		this.promotionDrivenSalesInr = promotionDrivenSalesInr;
	}

	public long getPaidBookings() {
		return paidBookings;
	}

	public void setPaidBookings(long paidBookings) {
		this.paidBookings = paidBookings;
	}
}