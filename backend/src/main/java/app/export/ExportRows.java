package app.export;

import app.dto.*;
import java.util.*;

public final class ExportRows {
	private ExportRows() {
	}

	public static Map<String, Object> filters(ReportFilter f, ReportKind kind) {
		var row = new LinkedHashMap<String, Object>();
		row.put("category", kind.name());
		row.put("startDate", f.startDate);
		row.put("endDate", f.endDate);
		row.put("location", f.location);
		row.put("vendorId", f.vendorId);
		return row;
	}

	private static Map<String, Object> metric(String key, Object value, Object change) {
		var row = new LinkedHashMap<String, Object>();
		row.put("metric", key);
		row.put("value", value);
		row.put("changePercent", change);
		return row;
	}

	private static Map<String, Object> metric(String key, KpiMetric<?> m) {
		return metric(key, m.getValue(), m.getChangePercent());
	}

	public static List<Map<String, Object>> vendorSummary(VendorSummaryResponse value) {
		var result = new ArrayList<Map<String, Object>>();
		result.add(metric("totalVendors", value.getTotalVendors()));
		result.add(metric("activeVendors", value.getActiveVendors()));
		result.add(metric("totalVendorEarningsInr", value.getTotalVendorEarningsInr()));
		result.add(metric("averageFulfillmentRate", value.getAverageFulfillmentRate()));
		return result;
	}

	public static List<Map<String, Object>> salesSummary(SalesSummaryResponse value) {
		var result = new ArrayList<Map<String, Object>>();
		result.add(metric("totalSalesInr", value.getTotalSalesInr()));
		result.add(metric("itemsSold", value.getItemsSold()));
		result.add(metric("averageOrderValueInr", value.getAverageOrderValueInr()));
		result.add(metric("promotionDrivenSalesInr", value.getPromotionDrivenSalesInr()));
		result.add(metric("paidBookings", value.getPaidBookings(), null));
		return result;
	}

	public static Map<String, Object> row(VendorMonthlyTrend value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("month", value.getMonth());
		result.put("totalBookings", value.getTotalBookings());
		result.put("totalEarningsInr", value.getTotalEarningsInr());
		return result;
	}

	public static Map<String, Object> row(BookingCategoryRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("category", value.getCategory());
		result.put("bookingCount", value.getBookingCount());
		result.put("sharePercent", value.getSharePercent());
		return result;
	}

	public static Map<String, Object> row(BookingStatusRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("category", value.getCategory());
		result.put("completed", value.getCompleted());
		result.put("pending", value.getPending());
		result.put("cancelled", value.getCancelled());
		return result;
	}

	public static Map<String, Object> row(TopVendorRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("rank", value.getRank());
		result.put("vendorId", value.getVendorId());
		result.put("vendorName", value.getVendorName());
		result.put("category", value.getCategory());
		result.put("acquisitionSource", value.getAcquisitionSource());
		result.put("totalEarningsInr", value.getTotalEarningsInr());
		return result;
	}

	public static Map<String, Object> row(VendorSourceRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("source", value.getSource());
		result.put("bookingCount", value.getBookingCount());
		return result;
	}

	public static Map<String, Object> row(VendorDetailRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("vendorId", value.getVendorId());
		result.put("vendorName", value.getVendorName());
		result.put("category", value.getCategory());
		result.put("totalBookings", value.getTotalBookings());
		result.put("totalEarningsInr", value.getTotalEarningsInr());
		result.put("fulfillmentRate", value.getFulfillmentRate());
		result.put("cancellationRate", value.getCancellationRate());
		result.put("rating", value.getRating());
		return result;
	}

	public static Map<String, Object> row(SalesCategoryRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("category", value.getCategory());
		result.put("salesAmountInr", value.getSalesAmountInr());
		result.put("sharePercent", value.getSharePercent());
		return result;
	}

	public static Map<String, Object> row(SalesItemRow value) {
		var result = new LinkedHashMap<String, Object>();
		result.put("rank", value.getRank());
		result.put("itemId", value.getItemId());
		result.put("itemName", value.getItemName());
		result.put("category", value.getCategory());
		result.put("paidBookingCount", value.getPaidBookingCount());
		result.put("unitsSold", value.getUnitsSold());
		result.put("salesInr", value.getSalesInr());
		result.put("averageOrderValueInr", value.getAverageOrderValueInr());
		result.put("promotionSalesInr", value.getPromotionSalesInr());
		result.put("rating", value.getRating());
		return result;
	}
}