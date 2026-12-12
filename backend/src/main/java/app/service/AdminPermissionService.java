package app.service;

import java.util.List;
import app.dto.AdminPermissionRequest;
import app.dto.AdminPermissionResponse;

public interface AdminPermissionService {

    List<AdminPermissionResponse> getAllPermissions();

    AdminPermissionResponse getPermissionById(Long permissionId);

    AdminPermissionResponse createPermission(AdminPermissionRequest request);
}