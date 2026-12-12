package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminCommissionRuleHistoryResponse;
import app.service.AdminCommissionRuleHistoryService;

@RestController
@RequestMapping("/api/admin/commissions/history")
public class AdminCommissionRuleHistoryController {

    private final AdminCommissionRuleHistoryService historyService;

    public AdminCommissionRuleHistoryController(
            AdminCommissionRuleHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getAllHistory() {
        return ResponseEntity.ok(historyService.getAllHistory());
    }

    @GetMapping("/{historyId}")
    public ResponseEntity<AdminCommissionRuleHistoryResponse> getHistoryById(
            @PathVariable Long historyId) {
        return ResponseEntity.ok(historyService.getHistoryById(historyId));
    }

    @GetMapping("/scope/{ruleScope}")
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getHistoryByScope(
            @PathVariable String ruleScope) {
        return ResponseEntity.ok(historyService.getHistoryByScope(ruleScope));
    }

    @GetMapping("/rule/{ruleScope}/{ruleId}")
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getHistoryByRule(
            @PathVariable String ruleScope,
            @PathVariable Long ruleId) {
        return ResponseEntity.ok(
                historyService.getHistoryByRule(ruleScope, ruleId));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getHistoryByVendor(
            @PathVariable String vendorId) {
        return ResponseEntity.ok(historyService.getHistoryByVendor(vendorId));
    }

    @GetMapping("/action/{actionType}")
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getHistoryByAction(
            @PathVariable String actionType) {
        return ResponseEntity.ok(historyService.getHistoryByAction(actionType));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<AdminCommissionRuleHistoryResponse>> getHistoryByDateRange(
            @RequestParam String fromDate,
            @RequestParam String toDate) {
        return ResponseEntity.ok(
                historyService.getHistoryByDateRange(fromDate, toDate));
    }
}
