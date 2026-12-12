
package app.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import app.dao.AdminGlobalCommissionDao;
import app.dto.AdminGlobalCommissionRequest;
import app.dto.AdminGlobalCommissionResponse;
import app.entity.AdminGlobalCommission;
import app.entity.AdminCommissionRuleHistory;
import app.service.AdminGlobalCommissionService;
import app.service.AdminCommissionRuleHistoryService;

@Service
@Transactional
public class AdminGlobalCommissionServiceImpl
        implements AdminGlobalCommissionService {

    private final AdminGlobalCommissionDao commissionDao;
    private final AdminCommissionRuleHistoryService historyService;

    public AdminGlobalCommissionServiceImpl(
            AdminGlobalCommissionDao commissionDao,
            AdminCommissionRuleHistoryService historyService) {
        this.commissionDao = commissionDao;
        this.historyService = historyService;
    }

    @Override
    public List<AdminGlobalCommissionResponse> getAllCommissions() {
        return commissionDao.getAllCommissions()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminGlobalCommissionResponse getCommissionById(Long commissionId) {
        return commissionDao.getCommissionById(commissionId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commission setting not found"));
    }

    // CREATE
    @Override
    public AdminGlobalCommissionResponse createCommission(
            AdminGlobalCommissionRequest request) {

        validateRequest(request);

        AdminGlobalCommission commission = new AdminGlobalCommission();

        commission.setCommissionType(
                request.getCommissionType().trim().toUpperCase(Locale.ROOT));
        commission.setCommissionValue(request.getCommissionValue());
        commission.setAppliesTo(normalizeAppliesTo(request.getAppliesTo()));
        commission.setEffectiveFrom(request.getEffectiveFrom());
        commission.setStatus("ACTIVE");
        commission.setCreatedBy(request.getCreatedBy());

        AdminGlobalCommission saved =
                commissionDao.saveCommission(commission);

        AdminCommissionRuleHistory history = new AdminCommissionRuleHistory();

        history.setRuleScope("GLOBAL");
        history.setRuleId(saved.getCommissionId());
        history.setVendorId(null);
        history.setActionType("CREATE");

        history.setNewCommissionType(saved.getCommissionType());
        history.setNewCommissionValue(saved.getCommissionValue());
        history.setNewAppliesTo(saved.getAppliesTo());
        history.setNewStatus(saved.getStatus());
        history.setNewEffectiveFrom(saved.getEffectiveFrom());

        history.setChangedBy(request.getCreatedBy());

        historyService.recordHistory(history);

        return mapToResponse(saved);
    }

    // UPDATE
    @Override
    public AdminGlobalCommissionResponse updateCommission(
            Long commissionId, AdminGlobalCommissionRequest request) {

        validateRequest(request);

        AdminGlobalCommission commission =
                commissionDao.getCommissionById(commissionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Commission setting not found"));

        AdminCommissionRuleHistory history = new AdminCommissionRuleHistory();

        history.setRuleScope("GLOBAL");
        history.setRuleId(commissionId);
        history.setVendorId(null);
        history.setActionType("UPDATE");

        history.setOldCommissionType(commission.getCommissionType());
        history.setOldCommissionValue(commission.getCommissionValue());
        history.setOldAppliesTo(commission.getAppliesTo());
        history.setOldStatus(commission.getStatus());
        history.setOldEffectiveFrom(commission.getEffectiveFrom());

        commission.setCommissionType(
                request.getCommissionType().trim().toUpperCase(Locale.ROOT));
        commission.setCommissionValue(request.getCommissionValue());
        commission.setAppliesTo(normalizeAppliesTo(request.getAppliesTo()));
        commission.setEffectiveFrom(request.getEffectiveFrom());
        commission.setUpdatedBy(request.getUpdatedBy());

        if (!commissionDao.updateCommission(commission)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Commission update failed");
        }

        history.setNewCommissionType(commission.getCommissionType());
        history.setNewCommissionValue(commission.getCommissionValue());
        history.setNewAppliesTo(commission.getAppliesTo());
        history.setNewStatus(commission.getStatus());
        history.setNewEffectiveFrom(commission.getEffectiveFrom());
        history.setChangedBy(request.getUpdatedBy());

        historyService.recordHistory(history);

        return getCommissionById(commissionId);
    }

    // STATUS CHANGE
    @Override
    public void updateCommissionStatus(
            Long commissionId, String status, String updatedBy) {

        if (status == null ||
                !(status.equalsIgnoreCase("ACTIVE")
                || status.equalsIgnoreCase("INACTIVE"))) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE");
        }

        AdminGlobalCommission commission =
                commissionDao.getCommissionById(commissionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Commission setting not found"));

        String newStatus = status.toUpperCase(Locale.ROOT);

        AdminCommissionRuleHistory history = new AdminCommissionRuleHistory();

        history.setRuleScope("GLOBAL");
        history.setRuleId(commissionId);
        history.setVendorId(null);
        history.setActionType("STATUS_CHANGE");

        history.setOldCommissionType(commission.getCommissionType());
        history.setNewCommissionType(commission.getCommissionType());

        history.setOldCommissionValue(commission.getCommissionValue());
        history.setNewCommissionValue(commission.getCommissionValue());

        history.setOldAppliesTo(commission.getAppliesTo());
        history.setNewAppliesTo(commission.getAppliesTo());

        history.setOldStatus(commission.getStatus());
        history.setNewStatus(newStatus);

        history.setOldEffectiveFrom(commission.getEffectiveFrom());
        history.setNewEffectiveFrom(commission.getEffectiveFrom());

        history.setChangedBy(updatedBy);

        commissionDao.updateCommissionStatus(
                commissionId, newStatus, updatedBy);

        historyService.recordHistory(history);
    }

    // DELETE
    @Override
    public void deleteCommission(Long commissionId) {

        AdminGlobalCommission commission =
                commissionDao.getCommissionById(commissionId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Commission setting not found"));

        AdminCommissionRuleHistory history = new AdminCommissionRuleHistory();

        history.setRuleScope("GLOBAL");
        history.setRuleId(commissionId);
        history.setVendorId(null);
        history.setActionType("DELETE");

        history.setOldCommissionType(commission.getCommissionType());
        history.setOldCommissionValue(commission.getCommissionValue());
        history.setOldAppliesTo(commission.getAppliesTo());
        history.setOldStatus(commission.getStatus());
        history.setOldEffectiveFrom(commission.getEffectiveFrom());

        history.setChangedBy(commission.getUpdatedBy() != null
                ? commission.getUpdatedBy()
                : commission.getCreatedBy());

        // Save history before deleting the commission
        historyService.recordHistory(history);

        if (!commissionDao.deleteCommission(commissionId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission setting not found");
        }
    }

    private void validateRequest(AdminGlobalCommissionRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getCommissionType() == null ||
                request.getCommissionType().isBlank()) {
            throw new IllegalArgumentException(
                    "Commission type is required");
        }

        String type = request.getCommissionType()
                .trim().toUpperCase(Locale.ROOT);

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

        if (request.getEffectiveFrom() == null) {
            throw new IllegalArgumentException(
                    "Effective date is required");
        }

        if (request.getAppliesTo() == null
                || request.getAppliesTo().isBlank()) {
            throw new IllegalArgumentException(
                    "Applicable products are required");
        }
    }

    private String normalizeAppliesTo(String appliesTo) {
        return appliesTo.trim().toUpperCase(Locale.ROOT);
    }

    private AdminGlobalCommissionResponse mapToResponse(
            AdminGlobalCommission commission) {

        AdminGlobalCommissionResponse response =
                new AdminGlobalCommissionResponse();

        response.setCommissionId(commission.getCommissionId());
        response.setCommissionType(commission.getCommissionType());
        response.setCommissionValue(commission.getCommissionValue());
        response.setAppliesTo(commission.getAppliesTo());
        response.setEffectiveFrom(commission.getEffectiveFrom());
        response.setStatus(commission.getStatus());
        response.setCreatedBy(commission.getCreatedBy());
        response.setUpdatedBy(commission.getUpdatedBy());
        response.setCreatedAt(commission.getCreatedAt());
        response.setUpdatedAt(commission.getUpdatedAt());

        return response;
    }
}
