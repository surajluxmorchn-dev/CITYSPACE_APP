package app.dto;

import java.math.BigDecimal;

public class VendorSummaryResponse {
    private KpiMetric<Long> totalVendors;
    private KpiMetric<Long> activeVendors;
    private KpiMetric<BigDecimal> totalVendorEarningsInr;
    private KpiMetric<BigDecimal> averageFulfillmentRate;

    public KpiMetric<Long> getTotalVendors() {
        return totalVendors;
    }

    public void setTotalVendors(KpiMetric<Long> totalVendors) {
        this.totalVendors = totalVendors;
    }

    public KpiMetric<Long> getActiveVendors() {
        return activeVendors;
    }

    public void setActiveVendors(KpiMetric<Long> activeVendors) {
        this.activeVendors = activeVendors;
    }

    public KpiMetric<BigDecimal> getTotalVendorEarningsInr() {
        return totalVendorEarningsInr;
    }

    public void setTotalVendorEarningsInr(KpiMetric<BigDecimal> totalVendorEarningsInr) {
        this.totalVendorEarningsInr = totalVendorEarningsInr;
    }

    public KpiMetric<BigDecimal> getAverageFulfillmentRate() {
        return averageFulfillmentRate;
    }

    public void setAverageFulfillmentRate(KpiMetric<BigDecimal> averageFulfillmentRate) {
        this.averageFulfillmentRate = averageFulfillmentRate;
    }
}