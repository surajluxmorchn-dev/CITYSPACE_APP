package app.controller.AdminControllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AdminPermissionRequest;
import app.dto.AdminPermissionResponse;
import app.service.AdminPermissionService;

@RestController
@RequestMapping("/api/admin/permissions")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminPermissionController {

    private final AdminPermissionService permissionService;

    public AdminPermissionController(
            AdminPermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    public ResponseEntity<?> getAllPermissions() {

        try {
            List<AdminPermissionResponse> permissions =
                    permissionService.getAllPermissions();

            return ResponseEntity.ok(permissions);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{permissionId}")
    public ResponseEntity<?> getPermissionById(
            @PathVariable Long permissionId) {

        try {
            return ResponseEntity.ok(
                    permissionService.getPermissionById(permissionId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createPermission(
            @RequestBody AdminPermissionRequest request) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(permissionService.createPermission(request));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
