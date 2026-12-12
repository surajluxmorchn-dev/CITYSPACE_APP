package app.dto;

public class FailedPaymentInsight {
	private String insightType;
	private String title;
	private String description;
	private long affectedCount;
	public String getInsightType() {
		return insightType;
	}
	public void setInsightType(String insightType) {
		this.insightType = insightType;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public long getAffectedCount() {
		return affectedCount;
	}
	public void setAffectedCount(long affectedCount) {
		this.affectedCount = affectedCount;
	}

}
