package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminRoleRequest;
import app.dto.AdminRoleResponse;
import app.service.AdminRoleService;

@RestController
@RequestMapping("/api/admin/roles")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminRoleController {

    private final AdminRoleService roleService;

    public AdminRoleController(AdminRoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public ResponseEntity<?> getAllRoles(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        try {
            List<AdminRoleResponse> roles =
                    roleService.getAllRoles(status, keyword);

            return ResponseEntity.ok(roles);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<?> getRoleById(@PathVariable Long roleId) {

        try {
            return ResponseEntity.ok(
                    roleService.getRoleById(roleId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createRole(
            @RequestBody AdminRoleRequest request) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(roleService.createRole(request));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{roleId}")
    public ResponseEntity<?> updateRole(
            @PathVariable Long roleId,
            @RequestBody AdminRoleRequest request) {

        try {
            return ResponseEntity.ok(
                    roleService.updateRole(roleId, request));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<?> deleteRole(
            @PathVariable Long roleId) {

        try {
            roleService.deleteRole(roleId);

            return ResponseEntity.ok("Role deleted successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
