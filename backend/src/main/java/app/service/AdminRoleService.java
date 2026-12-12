package app.service;

import java.util.List;
import app.dto.AdminRoleRequest;
import app.dto.AdminRoleResponse;

public interface AdminRoleService {

    List<AdminRoleResponse> getAllRoles(String status, String keyword);

    AdminRoleResponse getRoleById(Long roleId);

    AdminRoleResponse createRole(AdminRoleRequest request);

    AdminRoleResponse updateRole(Long roleId, AdminRoleRequest request);

    void deleteRole(Long roleId);
}