package app.dao;

import java.util.List;

import app.entity.AdminRolePermission;

public interface AdminRolePermissionDao {

    List<AdminRolePermission> getRolePermissions(Long roleId);

    boolean assignPermissions(Long roleId, List<Long> permissionIds);

    boolean removePermissions(Long roleId);

    boolean removePermission(Long roleId, Long permissionId);

}
