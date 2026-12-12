package app.dto;

import java.util.List;

public class SalesDashboardResponse {
	private SalesSummaryResponse summary;
	private List<SalesCategoryRow> salesByCategory = List.of();
	private List<SalesItemRow> itemPerformances = List.of();
	private List<SalesItemRow> topSellingItems = List.of();

	public SalesSummaryResponse getSummary() {
		return summary;
	}

	public void setSummary(SalesSummaryResponse summary) {
		this.summary = summary;
	}

	public List<SalesCategoryRow> getSalesByCategory() {
		return salesByCategory;
	}

	public void setSalesByCategory(List<SalesCategoryRow> salesByCategory) {
		this.salesByCategory = salesByCategory;
	}

	public List<SalesItemRow> getItemPerformances() {
		return itemPerformances;
	}

	public void setItemPerformances(List<SalesItemRow> itemPerformances) {
		this.itemPerformances = itemPerformances;
	}

	public List<SalesItemRow> getTopSellingItems() {
		return topSellingItems;
	}

	public void setTopSellingItems(List<SalesItemRow> topSellingItems) {
		this.topSellingItems = topSellingItems;
	}
}