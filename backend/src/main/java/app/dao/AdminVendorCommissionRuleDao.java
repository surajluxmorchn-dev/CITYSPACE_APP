package app.dao;

import java.util.List;

import app.entity.AdminVendorCommissionRule;

public interface AdminVendorCommissionRuleDao {

    List<AdminVendorCommissionRule> getAllRules();

    AdminVendorCommissionRule getRuleById(Long ruleId);

    List<AdminVendorCommissionRule> getRulesByVendorId(String vendorId);

    AdminVendorCommissionRule saveRule(AdminVendorCommissionRule rule);

    boolean updateRule(AdminVendorCommissionRule rule);

    boolean updateRuleStatus(Long ruleId, String status, String updatedBy);

    boolean deleteRule(Long ruleId);
}