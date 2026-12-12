package app.dto;

import java.math.BigDecimal;

public class SalesItemRow {
	private long rank;
	private String itemId;
	private String itemName;
	private String category;
	private long paidBookingCount;
	private Long unitsSold;
	private BigDecimal salesInr;
	private BigDecimal averageOrderValueInr;
	private BigDecimal promotionSalesInr;
	private BigDecimal rating;

	public long getRank() {
		return rank;
	}

	public void setRank(long rank) {
		this.rank = rank;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public long getPaidBookingCount() {
		return paidBookingCount;
	}

	public void setPaidBookingCount(long paidBookingCount) {
		this.paidBookingCount = paidBookingCount;
	}

	public Long getUnitsSold() {
		return unitsSold;
	}

	public void setUnitsSold(Long unitsSold) {
		this.unitsSold = unitsSold;
	}

	public BigDecimal getSalesInr() {
		return salesInr;
	}

	public void setSalesInr(BigDecimal salesInr) {
		this.salesInr = salesInr;
	}

	public BigDecimal getAverageOrderValueInr() {
		return averageOrderValueInr;
	}

	public void setAverageOrderValueInr(BigDecimal averageOrderValueInr) {
		this.averageOrderValueInr = averageOrderValueInr;
	}

	public BigDecimal getPromotionSalesInr() {
		return promotionSalesInr;
	}

	public void setPromotionSalesInr(BigDecimal promotionSalesInr) {
		this.promotionSalesInr = promotionSalesInr;
	}

	public BigDecimal getRating() {
		return rating;
	}

	public void setRating(BigDecimal rating) {
		this.rating = rating;
	}
}