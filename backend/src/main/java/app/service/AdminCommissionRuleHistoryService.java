package app.service;

import java.util.List;

import app.dto.AdminCommissionRuleHistoryResponse;
import app.entity.AdminCommissionRuleHistory;

public interface AdminCommissionRuleHistoryService {

    List<AdminCommissionRuleHistoryResponse> getAllHistory();

    AdminCommissionRuleHistoryResponse getHistoryById(Long historyId);

    List<AdminCommissionRuleHistoryResponse> getHistoryByScope(String ruleScope);

    List<AdminCommissionRuleHistoryResponse> getHistoryByRule(
            String ruleScope, Long ruleId);

    List<AdminCommissionRuleHistoryResponse> getHistoryByVendor(String vendorId);

    List<AdminCommissionRuleHistoryResponse> getHistoryByAction(String actionType);

    List<AdminCommissionRuleHistoryResponse> getHistoryByDateRange(
            String fromDate, String toDate);

    void recordHistory(AdminCommissionRuleHistory history);
}