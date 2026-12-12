package app.dto;

import java.math.BigDecimal;

public class SalesCategoryRow {
	private String category;
	private BigDecimal salesAmountInr;
	private BigDecimal sharePercent;

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public BigDecimal getSalesAmountInr() {
		return salesAmountInr;
	}

	public void setSalesAmountInr(BigDecimal salesAmountInr) {
		this.salesAmountInr = salesAmountInr;
	}

	public BigDecimal getSharePercent() {
		return sharePercent;
	}

	public void setSharePercent(BigDecimal sharePercent) {
		this.sharePercent = sharePercent;
	}
}