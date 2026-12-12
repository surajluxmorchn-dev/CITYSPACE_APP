package app.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import app.dao.AdminVendorCommissionRuleDao;
import app.dto.AdminVendorCommissionRuleRequest;
import app.dto.AdminVendorCommissionRuleResponse;
import app.entity.AdminVendorCommissionRule;
import app.service.AdminVendorCommissionRuleService;

@Service
public class AdminVendorCommissionRuleServiceImpl
        implements AdminVendorCommissionRuleService {

    private final AdminVendorCommissionRuleDao ruleDao;

    public AdminVendorCommissionRuleServiceImpl(
            AdminVendorCommissionRuleDao ruleDao) {
        this.ruleDao = ruleDao;
    }

    @Override
    public List<AdminVendorCommissionRuleResponse> getAllRules() {
        return ruleDao.getAllRules()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminVendorCommissionRuleResponse getRuleById(Long ruleId) {
        AdminVendorCommissionRule rule = ruleDao.getRuleById(ruleId);

        if (rule == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission rule not found");
        }

        return mapToResponse(rule);
    }

    @Override
    public List<AdminVendorCommissionRuleResponse> getRulesByVendorId(
            String vendorId) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        return ruleDao.getRulesByVendorId(vendorId.trim())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminVendorCommissionRuleResponse createRule(
            AdminVendorCommissionRuleRequest request) {

        validateRequest(request);

        AdminVendorCommissionRule rule = new AdminVendorCommissionRule();

        rule.setVendorId(request.getVendorId().trim());
        rule.setCommissionType(
                request.getCommissionType().trim().toUpperCase(Locale.ROOT));
        rule.setCommissionValue(request.getCommissionValue());
        rule.setAppliesTo(request.getAppliesTo().trim().toUpperCase(Locale.ROOT));
        rule.setEffectiveFrom(request.getEffectiveFrom());
        rule.setStatus("ACTIVE");
        rule.setCreatedBy(request.getCreatedBy());

        AdminVendorCommissionRule savedRule = ruleDao.saveRule(rule);

        return mapToResponse(savedRule);
    }

    @Override
    public AdminVendorCommissionRuleResponse updateRule(
            Long ruleId,
            AdminVendorCommissionRuleRequest request) {

        validateRequest(request);

        AdminVendorCommissionRule existingRule = ruleDao.getRuleById(ruleId);

        if (existingRule == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission rule not found");
        }

        existingRule.setVendorId(request.getVendorId().trim());
        existingRule.setCommissionType(
                request.getCommissionType().trim().toUpperCase(Locale.ROOT));
        existingRule.setCommissionValue(request.getCommissionValue());
        existingRule.setAppliesTo(request.getAppliesTo().trim().toUpperCase(Locale.ROOT));
        existingRule.setEffectiveFrom(request.getEffectiveFrom());
        existingRule.setUpdatedBy(request.getUpdatedBy());

        boolean updated = ruleDao.updateRule(existingRule);

        if (!updated) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission rule was not updated");
        }

        return getRuleById(ruleId);
    }

    @Override
    public boolean updateRuleStatus(Long ruleId, String status, String updatedBy) {

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status is required");
        }

        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);

        if (!normalizedStatus.equals("ACTIVE")
                && !normalizedStatus.equals("INACTIVE")) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE");
        }

        if (ruleDao.getRuleById(ruleId) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission rule not found");
        }

        return ruleDao.updateRuleStatus(ruleId, normalizedStatus, updatedBy);
    }

    @Override
    public boolean deleteRule(Long ruleId) {

        if (ruleDao.getRuleById(ruleId) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission rule not found");
        }

        return ruleDao.deleteRule(ruleId);
    }

    private void validateRequest(AdminVendorCommissionRuleRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getVendorId() == null
                || request.getVendorId().trim().isEmpty()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (request.getCommissionType() == null) {
            throw new IllegalArgumentException("Commission type is required");
        }

        String type = request.getCommissionType().trim().toUpperCase(Locale.ROOT);

        if (!type.equals("PERCENTAGE") && !type.equals("FIXED")) {
            throw new IllegalArgumentException(
                    "Commission type must be PERCENTAGE or FIXED");
        }

        BigDecimal value = request.getCommissionValue();

        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Commission value must be greater than zero");
        }

        if (type.equals("PERCENTAGE")
                && value.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                    "Percentage commission cannot exceed 100");
        }

        if (request.getAppliesTo() == null
                || request.getAppliesTo().trim().isEmpty()) {
            throw new IllegalArgumentException("Applies To is required");
        }

        if (request.getEffectiveFrom() == null) {
            throw new IllegalArgumentException("Effective From date is required");
        }
    }

    private AdminVendorCommissionRuleResponse mapToResponse(
            AdminVendorCommissionRule rule) {

        AdminVendorCommissionRuleResponse response =
                new AdminVendorCommissionRuleResponse();

        response.setRuleId(rule.getRuleId());
        response.setVendorId(rule.getVendorId());
        response.setCommissionType(rule.getCommissionType());
        response.setCommissionValue(rule.getCommissionValue());
        response.setAppliesTo(rule.getAppliesTo());
        response.setEffectiveFrom(rule.getEffectiveFrom());
        response.setStatus(rule.getStatus());
        response.setCreatedBy(rule.getCreatedBy());
        response.setUpdatedBy(rule.getUpdatedBy());
        response.setCreatedAt(rule.getCreatedAt());
        response.setUpdatedAt(rule.getUpdatedAt());

        return response;
    }
}