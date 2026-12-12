package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.AdminPermission;

public interface AdminPermissionDao {

    List<AdminPermission> getAllPermissions();

    List<AdminPermission> getPermissionsByRoleId(Long roleId);

    Optional<AdminPermission> getPermissionById(Long permissionId);

    Optional<AdminPermission> getPermissionByKey(String permissionKey);

    AdminPermission savePermission(AdminPermission permission);

}