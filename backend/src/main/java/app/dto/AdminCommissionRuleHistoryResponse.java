package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AdminCommissionRuleHistoryResponse {

    private Long historyId;
    private String ruleScope;
    private Long ruleId;
    private String vendorId;
    private String actionType;
    private String oldCommissionType;
    private String newCommissionType;
    private BigDecimal oldCommissionValue;
    private BigDecimal newCommissionValue;
    private String oldAppliesTo;
    private String newAppliesTo;
    private String oldStatus;
    private String newStatus;
    private LocalDate oldEffectiveFrom;
    private LocalDate newEffectiveFrom;
    private String changedBy;
    private LocalDateTime changedAt;

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }

    public String getRuleScope() { return ruleScope; }
    public void setRuleScope(String ruleScope) { this.ruleScope = ruleScope; }

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getOldCommissionType() { return oldCommissionType; }
    public void setOldCommissionType(String oldCommissionType) {
        this.oldCommissionType = oldCommissionType;
    }

    public String getNewCommissionType() { return newCommissionType; }
    public void setNewCommissionType(String newCommissionType) {
        this.newCommissionType = newCommissionType;
    }

    public BigDecimal getOldCommissionValue() { return oldCommissionValue; }
    public void setOldCommissionValue(BigDecimal oldCommissionValue) {
        this.oldCommissionValue = oldCommissionValue;
    }

    public BigDecimal getNewCommissionValue() { return newCommissionValue; }
    public void setNewCommissionValue(BigDecimal newCommissionValue) {
        this.newCommissionValue = newCommissionValue;
    }

    public String getOldAppliesTo() { return oldAppliesTo; }
    public void setOldAppliesTo(String oldAppliesTo) {
        this.oldAppliesTo = oldAppliesTo;
    }

    public String getNewAppliesTo() { return newAppliesTo; }
    public void setNewAppliesTo(String newAppliesTo) {
        this.newAppliesTo = newAppliesTo;
    }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public LocalDate getOldEffectiveFrom() { return oldEffectiveFrom; }
    public void setOldEffectiveFrom(LocalDate oldEffectiveFrom) {
        this.oldEffectiveFrom = oldEffectiveFrom;
    }

    public LocalDate getNewEffectiveFrom() { return newEffectiveFrom; }
    public void setNewEffectiveFrom(LocalDate newEffectiveFrom) {
        this.newEffectiveFrom = newEffectiveFrom;
    }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}