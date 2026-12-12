
package app.controller.AdminControllers;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminRequest;
import app.dto.AdminResponse;
import app.dto.AdminSummaryResponse;
import app.dto.AdminPageResponse;
import app.service.AdminService;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Get all admins with search, filters and pagination
    @GetMapping
    public ResponseEntity<?> getAllAdmins(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {

        try {
            AdminPageResponse response =
                    adminService.getAllAdmins(
                            role, status, keyword, page, size
                    );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Export admins as CSV without pagination
    @GetMapping("/export")
    public ResponseEntity<?> exportAdmins(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        try {
            List<AdminResponse> admins =
                    adminService.exportAdmins(
                            role, status, keyword
                    );

            StringBuilder csv = new StringBuilder();

            // CSV header
            csv.append(
                    "Admin ID,Admin Name,Email,Email Verified,"
                    + "Role,Role ID,Status,Created At,Updated At\n"
            );

            // CSV rows
            for (AdminResponse admin : admins) {

                csv.append(admin.getAdminId()).append(",");
                csv.append(escapeCsv(admin.getAdminName())).append(",");
                csv.append(escapeCsv(admin.getEmail())).append(",");
                csv.append(admin.getEmailVerified()).append(",");
                csv.append(escapeCsv(admin.getRole())).append(",");
                csv.append(admin.getRoleId()).append(",");
                csv.append(escapeCsv(admin.getStatus())).append(",");
                csv.append(escapeCsv(
                        admin.getCreatedAt() != null
                                ? admin.getCreatedAt().toString()
                                : ""
                )).append(",");
                csv.append(escapeCsv(
                        admin.getUpdatedAt() != null
                                ? admin.getUpdatedAt().toString()
                                : ""
                )).append("\n");
            }

            byte[] csvBytes = csv.toString()
                    .getBytes(StandardCharsets.UTF_8);

            HttpHeaders headers = new HttpHeaders();

            headers.setContentType(
                    new MediaType("text", "csv", StandardCharsets.UTF_8)
            );

            headers.setContentDispositionFormData(
                    "attachment",
                    "admins.csv"
            );

            headers.setContentLength(csvBytes.length);

            return new ResponseEntity<>(
                    csvBytes,
                    headers,
                    HttpStatus.OK
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Escape special CSV characters
    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        String escaped = value.replace("\"", "\"\"");

        return "\"" + escaped + "\"";
    }

    // Dashboard summary
    @GetMapping("/summary")
    public ResponseEntity<AdminSummaryResponse> getSummary() {

        return ResponseEntity.ok(
                adminService.getAdminSummary()
        );
    }

    // Get admin by ID
    @GetMapping("/{adminId}")
    public ResponseEntity<?> getAdminById(
            @PathVariable Long adminId) {

        try {
            return ResponseEntity.ok(
                    adminService.getAdminById(adminId)
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ex.getMessage());
        }
    }

    // Create admin
    @PostMapping
    public ResponseEntity<?> createAdmin(
            @RequestBody AdminRequest request) {

        try {
            AdminResponse response =
                    adminService.createAdmin(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Update admin
    @PutMapping("/{adminId}")
    public ResponseEntity<?> updateAdmin(
            @PathVariable Long adminId,
            @RequestBody AdminRequest request) {

        try {
            AdminResponse response =
                    adminService.updateAdmin(adminId, request);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Activate / Deactivate admin
    @PatchMapping("/{adminId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long adminId,
            @RequestParam String status,
            @RequestParam(required = false) String updatedBy) {

        try {
            adminService.updateAdminStatus(
                    adminId, status, updatedBy
            );

            return ResponseEntity.ok(
                    "Admin status updated successfully"
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }

    // Delete admin
    @DeleteMapping("/{adminId}")
    public ResponseEntity<?> deleteAdmin(
            @PathVariable Long adminId) {

        try {
            adminService.deleteAdmin(adminId);

            return ResponseEntity.ok(
                    "Admin deleted successfully"
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getMessage());
        }
    }
}
