
package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminGlobalCommissionRequest;
import app.dto.AdminGlobalCommissionResponse;
import app.service.AdminGlobalCommissionService;

@RestController
@RequestMapping("/api/admin/commissions/global")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminGlobalCommissionController {

    private final AdminGlobalCommissionService commissionService;

    public AdminGlobalCommissionController(
            AdminGlobalCommissionService commissionService) {
        this.commissionService = commissionService;
    }

    // Get all global commissions
    @GetMapping
    public ResponseEntity<List<AdminGlobalCommissionResponse>>
            getAllCommissions() {

        return ResponseEntity.ok(
                commissionService.getAllCommissions());
    }

    // Get commission by ID
    @GetMapping("/{commissionId}")
    public ResponseEntity<AdminGlobalCommissionResponse>
            getCommissionById(
                    @PathVariable Long commissionId) {

        return ResponseEntity.ok(
                commissionService.getCommissionById(commissionId));
    }

    // Create global commission
    @PostMapping
    public ResponseEntity<?> createCommission(
            @RequestBody AdminGlobalCommissionRequest request) {

        try {
            AdminGlobalCommissionResponse response =
                    commissionService.createCommission(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Update global commission
    @PutMapping("/{commissionId}")
    public ResponseEntity<?> updateCommission(
            @PathVariable Long commissionId,
            @RequestBody AdminGlobalCommissionRequest request) {

        try {
            AdminGlobalCommissionResponse response =
                    commissionService.updateCommission(
                            commissionId, request);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Activate / Deactivate commission
    @PatchMapping("/{commissionId}/status")
    public ResponseEntity<?> updateCommissionStatus(
            @PathVariable Long commissionId,
            @RequestParam String status,
            @RequestParam(required = false) String updatedBy) {

        try {
            commissionService.updateCommissionStatus(
                    commissionId, status, updatedBy);

            return ResponseEntity.ok(
                    java.util.Map.of(
                            "message",
                            "Commission status updated successfully",
                            "status",
                            status.toUpperCase()));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Delete global commission
    @DeleteMapping("/{commissionId}")
    public ResponseEntity<?> deleteCommission(
            @PathVariable Long commissionId) {

        try {
            commissionService.deleteCommission(commissionId);

            return ResponseEntity.ok(
                    java.util.Map.of(
                            "message",
                            "Commission deleted successfully",
                            "commissionId",
                            commissionId));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }
}
