package app.controller.AdminControllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminRolePermissionRequest;
import app.service.AdminRolePermissionService;

@RestController
@RequestMapping("/api/admin/role-permissions")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminRolePermissionController {

    private final AdminRolePermissionService rolePermissionService;

    public AdminRolePermissionController(
            AdminRolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<?> getPermissionsByRole(
            @PathVariable Long roleId) {

        try {
            return ResponseEntity.ok(
                    rolePermissionService.getPermissionsByRole(roleId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping
    public ResponseEntity<?> assignPermissions(
            @RequestBody AdminRolePermissionRequest request) {

        try {
            return ResponseEntity.ok(
                    rolePermissionService.assignPermissions(request));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
