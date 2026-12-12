package app.service;

import java.util.List;

import app.dto.AdminVendorCommissionRuleRequest;
import app.dto.AdminVendorCommissionRuleResponse;

public interface AdminVendorCommissionRuleService {

    List<AdminVendorCommissionRuleResponse> getAllRules();

    AdminVendorCommissionRuleResponse getRuleById(Long ruleId);

    List<AdminVendorCommissionRuleResponse> getRulesByVendorId(String vendorId);

    AdminVendorCommissionRuleResponse createRule(
            AdminVendorCommissionRuleRequest request);

    AdminVendorCommissionRuleResponse updateRule(
            Long ruleId,
            AdminVendorCommissionRuleRequest request);

    boolean updateRuleStatus(Long ruleId, String status, String updatedBy);

    boolean deleteRule(Long ruleId);
}