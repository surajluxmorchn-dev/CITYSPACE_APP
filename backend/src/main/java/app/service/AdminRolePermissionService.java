package app.service;

import app.dto.AdminRolePermissionRequest;
import app.dto.AdminRolePermissionResponse;

public interface AdminRolePermissionService {

    AdminRolePermissionResponse getPermissionsByRole(Long roleId);

    AdminRolePermissionResponse assignPermissions(
            AdminRolePermissionRequest request);
}