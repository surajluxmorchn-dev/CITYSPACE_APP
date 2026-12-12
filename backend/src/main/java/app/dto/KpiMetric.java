package app.dto;

import java.math.BigDecimal;

public class KpiMetric<T> {
	private T value;
	private BigDecimal changePercent;

	public T getValue() {
		return value;
	}

	public void setValue(T value) {
		this.value = value;
	}

	public BigDecimal getChangePercent() {
		return changePercent;
	}

	public void setChangePercent(BigDecimal changePercent) {
		this.changePercent = changePercent;
	}
}