package app.dto;

import java.math.BigDecimal;

public class FailedPaymentRecove {

    private long totalFailedOrders;
    private long recoveredOrders;
    private long unsuccessfulOrders;
    private BigDecimal recoveredAmount;

    public long getTotalFailedOrders() {
        return totalFailedOrders;
    }

    public void setTotalFailedOrders(long totalFailedOrders) {
        this.totalFailedOrders = totalFailedOrders;
    }

    public long getRecoveredOrders() {
        return recoveredOrders;
    }

    public void setRecoveredOrders(long recoveredOrders) {
        this.recoveredOrders = recoveredOrders;
    }

    public long getUnsuccessfulOrders() {
        return unsuccessfulOrders;
    }

    public void setUnsuccessfulOrders(long unsuccessfulOrders) {
        this.unsuccessfulOrders = unsuccessfulOrders;
    }

    public BigDecimal getRecoveredAmount() {
        return recoveredAmount;
    }

    public void setRecoveredAmount(BigDecimal recoveredAmount) {
        this.recoveredAmount = recoveredAmount;
    }
}
