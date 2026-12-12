package app.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

import app.dao.AdminCommissionRuleHistoryDao;
import app.dto.AdminCommissionRuleHistoryResponse;
import app.entity.AdminCommissionRuleHistory;
import app.service.AdminCommissionRuleHistoryService;

@Service
public class AdminCommissionRuleHistoryServiceImpl
        implements AdminCommissionRuleHistoryService {

    private final AdminCommissionRuleHistoryDao historyDao;

    public AdminCommissionRuleHistoryServiceImpl(
            AdminCommissionRuleHistoryDao historyDao) {
        this.historyDao = historyDao;
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getAllHistory() {
        return historyDao.getAllHistory().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminCommissionRuleHistoryResponse getHistoryById(Long historyId) {
        AdminCommissionRuleHistory history =
                historyDao.getHistoryById(historyId);

        if (history == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Commission history not found");
        }

        return mapToResponse(history);
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getHistoryByScope(
            String ruleScope) {

        String scope = ruleScope.trim().toUpperCase(Locale.ROOT);

        if (!scope.equals("GLOBAL") && !scope.equals("VENDOR")) {
            throw new IllegalArgumentException(
                    "Rule scope must be GLOBAL or VENDOR");
        }

        return historyDao.getHistoryByScope(scope).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getHistoryByRule(
            String ruleScope, Long ruleId) {

        String scope = ruleScope.trim().toUpperCase(Locale.ROOT);

        if (!scope.equals("GLOBAL") && !scope.equals("VENDOR")) {
            throw new IllegalArgumentException(
                    "Rule scope must be GLOBAL or VENDOR");
        }

        return historyDao.getHistoryByRule(scope, ruleId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getHistoryByVendor(
            String vendorId) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        return historyDao.getHistoryByVendor(vendorId.trim()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getHistoryByAction(
            String actionType) {

        if (actionType == null || actionType.trim().isEmpty()) {
            throw new IllegalArgumentException("Action type is required");
        }

        return historyDao.getHistoryByAction(
                actionType.trim().toUpperCase(Locale.ROOT)).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdminCommissionRuleHistoryResponse> getHistoryByDateRange(
            String fromDate, String toDate) {

        LocalDate from;
        LocalDate to;

        try {
            from = LocalDate.parse(fromDate);
            to = LocalDate.parse(toDate);
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Dates must use yyyy-MM-dd format");
        }

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "From date cannot be after To date");
        }

        return historyDao.getHistoryByDateRange(
                from.toString(), to.toString()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void recordHistory(AdminCommissionRuleHistory history) {
        historyDao.saveHistory(history);
    }

    private AdminCommissionRuleHistoryResponse mapToResponse(
            AdminCommissionRuleHistory history) {

        AdminCommissionRuleHistoryResponse response =
                new AdminCommissionRuleHistoryResponse();

        response.setHistoryId(history.getHistoryId());
        response.setRuleScope(history.getRuleScope());
        response.setRuleId(history.getRuleId());
        response.setVendorId(history.getVendorId());
        response.setActionType(history.getActionType());
        response.setOldCommissionType(history.getOldCommissionType());
        response.setNewCommissionType(history.getNewCommissionType());
        response.setOldCommissionValue(history.getOldCommissionValue());
        response.setNewCommissionValue(history.getNewCommissionValue());
        response.setOldAppliesTo(history.getOldAppliesTo());
        response.setNewAppliesTo(history.getNewAppliesTo());
        response.setOldStatus(history.getOldStatus());
        response.setNewStatus(history.getNewStatus());
        response.setOldEffectiveFrom(history.getOldEffectiveFrom());
        response.setNewEffectiveFrom(history.getNewEffectiveFrom());
        response.setChangedBy(history.getChangedBy());
        response.setChangedAt(history.getChangedAt());

        return response;
    }
}