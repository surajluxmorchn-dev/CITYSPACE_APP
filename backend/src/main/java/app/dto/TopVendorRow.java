package app.dto;

import java.math.BigDecimal;

public class TopVendorRow {
    private long rank;
    private String vendorId;
    private String vendorName;
    private String category;
    private String acquisitionSource;
    private BigDecimal totalEarningsInr;

    public long getRank() {
        return rank;
    }

    public void setRank(long rank) {
        this.rank = rank;
    }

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

    public String getAcquisitionSource() {
        return acquisitionSource;
    }

    public void setAcquisitionSource(String acquisitionSource) {
        this.acquisitionSource = acquisitionSource;
    }

    public BigDecimal getTotalEarningsInr() {
        return totalEarningsInr;
    }

    public void setTotalEarningsInr(BigDecimal totalEarningsInr) {
        this.totalEarningsInr = totalEarningsInr;
    }
}