package app.dto;

import java.math.BigDecimal;

public class VendorMonthlyTrend {
    private String month;
    private long totalBookings;
    private BigDecimal totalEarningsInr;

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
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
}