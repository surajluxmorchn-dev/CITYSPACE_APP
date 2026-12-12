package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminVendorCommissionRuleRequest;
import app.dto.AdminVendorCommissionRuleResponse;
import app.service.AdminVendorCommissionRuleService;

@RestController
@RequestMapping("/api/admin/commissions/vendor-rules")
public class AdminVendorCommissionRuleController {

    private final AdminVendorCommissionRuleService ruleService;

    public AdminVendorCommissionRuleController(
            AdminVendorCommissionRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ResponseEntity<List<AdminVendorCommissionRuleResponse>> getAllRules() {
        return ResponseEntity.ok(ruleService.getAllRules());
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<AdminVendorCommissionRuleResponse> getRuleById(
            @PathVariable Long ruleId) {
        return ResponseEntity.ok(ruleService.getRuleById(ruleId));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<AdminVendorCommissionRuleResponse>> getRulesByVendorId(
            @PathVariable String vendorId) {
        return ResponseEntity.ok(ruleService.getRulesByVendorId(vendorId));
    }

    @PostMapping
    public ResponseEntity<AdminVendorCommissionRuleResponse> createRule(
            @RequestBody AdminVendorCommissionRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ruleService.createRule(request));
    }

    @PutMapping("/{ruleId}")
    public ResponseEntity<AdminVendorCommissionRuleResponse> updateRule(
            @PathVariable Long ruleId,
            @RequestBody AdminVendorCommissionRuleRequest request) {
        return ResponseEntity.ok(ruleService.updateRule(ruleId, request));
    }

    @PatchMapping("/{ruleId}/status")
    public ResponseEntity<String> updateRuleStatus(
            @PathVariable Long ruleId,
            @RequestParam String status,
            @RequestParam(required = false) String updatedBy) {

        boolean updated = ruleService.updateRuleStatus(
                ruleId, status, updatedBy);

        return updated
                ? ResponseEntity.ok("Commission rule status updated successfully")
                : ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Commission rule not found");
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<String> deleteRule(@PathVariable Long ruleId) {

        boolean deleted = ruleService.deleteRule(ruleId);

        return deleted
                ? ResponseEntity.ok("Commission rule deleted successfully")
                : ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Commission rule not found");
    }
}