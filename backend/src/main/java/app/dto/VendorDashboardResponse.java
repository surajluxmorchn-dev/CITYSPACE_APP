package app.dto;

import java.util.List;

public class VendorDashboardResponse {
    private VendorSummaryResponse summary;
    private List<VendorMonthlyTrend> monthlyTrend = List.of();
    private BookingCategoryBreakdown bookingsByCategory;
    private List<BookingStatusRow> bookingStatusBreakdown = List.of();
    private List<TopVendorRow> topVendors = List.of();
    private List<VendorSourceRow> acquisitionSources = List.of();
    private VendorDetailsPage vendorDetails;

    public VendorSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(VendorSummaryResponse summary) {
        this.summary = summary;
    }

    public List<VendorMonthlyTrend> getMonthlyTrend() {
        return monthlyTrend;
    }

    public void setMonthlyTrend(List<VendorMonthlyTrend> monthlyTrend) {
        this.monthlyTrend = monthlyTrend;
    }

    public BookingCategoryBreakdown getBookingsByCategory() {
        return bookingsByCategory;
    }

    public void setBookingsByCategory(BookingCategoryBreakdown bookingsByCategory) {
        this.bookingsByCategory = bookingsByCategory;
    }

    public List<BookingStatusRow> getBookingStatusBreakdown() {
        return bookingStatusBreakdown;
    }

    public void setBookingStatusBreakdown(List<BookingStatusRow> bookingStatusBreakdown) {
        this.bookingStatusBreakdown = bookingStatusBreakdown;
    }

    public List<TopVendorRow> getTopVendors() {
        return topVendors;
    }

    public void setTopVendors(List<TopVendorRow> topVendors) {
        this.topVendors = topVendors;
    }

    public List<VendorSourceRow> getAcquisitionSources() {
        return acquisitionSources;
    }

    public void setAcquisitionSources(List<VendorSourceRow> acquisitionSources) {
        this.acquisitionSources = acquisitionSources;
    }

    public VendorDetailsPage getVendorDetails() {
        return vendorDetails;
    }

    public void setVendorDetails(VendorDetailsPage vendorDetails) {
        this.vendorDetails = vendorDetails;
    }
}