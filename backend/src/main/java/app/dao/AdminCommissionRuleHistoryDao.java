package app.dao;

import java.util.List;

import app.entity.AdminCommissionRuleHistory;

public interface AdminCommissionRuleHistoryDao {

    List<AdminCommissionRuleHistory> getAllHistory();

    AdminCommissionRuleHistory getHistoryById(Long historyId);

    List<AdminCommissionRuleHistory> getHistoryByScope(String ruleScope);

    List<AdminCommissionRuleHistory> getHistoryByRule(
            String ruleScope, Long ruleId);

    List<AdminCommissionRuleHistory> getHistoryByVendor(String vendorId);

    List<AdminCommissionRuleHistory> getHistoryByAction(String actionType);

    List<AdminCommissionRuleHistory> getHistoryByDateRange(
            String fromDate, String toDate);

    void saveHistory(AdminCommissionRuleHistory history);
}