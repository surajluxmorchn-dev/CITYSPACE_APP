package app.dto;

import java.math.BigDecimal;

public class VendorDetailRow {
	private String vendorId;
	private String vendorName;
	private String category;
	private long totalBookings;
	private BigDecimal totalEarningsInr;
	private BigDecimal fulfillmentRate;
	private BigDecimal cancellationRate;
	private BigDecimal rating;

	public String getVendorId() {
		return vendorId;
	}

	public void setVendorId(String vendorId) {
		this.vendorId = vendorId;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public long getTotalBookings() {
		return totalBookings;
	}

	public void setTotalBookings(long totalBookings) {
		this.totalBookings = totalBookings;
	}

	public BigDecimal getTotalEarningsInr() {
		return totalEarningsInr;
	}

	public void setTotalEarningsInr(BigDecimal totalEarningsInr) {
		this.totalEarningsInr = totalEarningsInr;
	}

	public BigDecimal getFulfillmentRate() {
		return fulfillmentRate;
	}

	public void setFulfillmentRate(BigDecimal fulfillmentRate) {
		this.fulfillmentRate = fulfillmentRate;
	}

	public BigDecimal getCancellationRate() {
		return cancellationRate;
	}

	public void setCancellationRate(BigDecimal cancellationRate) {
		this.cancellationRate = cancellationRate;
	}

	public BigDecimal getRating() {
		return rating;
	}

	public void setRating(BigDecimal rating) {
		this.rating = rating;
	}
}