package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminRoleDao;
import app.dao.AdminPermissionDao;
import app.dao.AdminRolePermissionDao;
import app.dto.AdminRolePermissionRequest;
import app.dto.AdminRolePermissionResponse;
import app.dto.AdminPermissionResponse;
import app.entity.AdminPermission;
import app.entity.AdminRole;
import app.service.AdminRolePermissionService;

@Service
public class AdminRolePermissionServiceImpl
        implements AdminRolePermissionService {

    private final AdminRoleDao roleDao;
    private final AdminPermissionDao permissionDao;
    private final AdminRolePermissionDao rolePermissionDao;

    public AdminRolePermissionServiceImpl(
            AdminRoleDao roleDao,
            AdminPermissionDao permissionDao,
            AdminRolePermissionDao rolePermissionDao) {

        this.roleDao = roleDao;
        this.permissionDao = permissionDao;
        this.rolePermissionDao = rolePermissionDao;
    }

    @Override
    public AdminRolePermissionResponse getPermissionsByRole(
            Long roleId) {

        AdminRole role = roleDao.getRoleById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found"));

        List<AdminPermissionResponse> permissions =
                permissionDao.getPermissionsByRoleId(roleId)
                        .stream()
                        .map(this::mapPermission)
                        .collect(Collectors.toList());

        AdminRolePermissionResponse response =
                new AdminRolePermissionResponse();

        response.setRoleId(role.getRoleId());
        response.setRoleName(role.getRoleName());
        response.setPermissions(permissions);

        return response;
    }

    @Override
    @Transactional
    public AdminRolePermissionResponse assignPermissions(
            AdminRolePermissionRequest request) {

        if (request == null || request.getRoleId() == null) {
            throw new IllegalArgumentException("Role ID is required");
        }

        Long roleId = request.getRoleId();

        roleDao.getRoleById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found"));

        List<Long> permissionIds = request.getPermissionIds();

        if (permissionIds != null) {

            if (permissionIds.stream().anyMatch(
                    id -> id == null || id <= 0)) {
                throw new IllegalArgumentException(
                        "Invalid permission ID");
            }

            if (permissionIds.stream().distinct().count()
                    != permissionIds.size()) {
                throw new IllegalArgumentException(
                        "Duplicate permission IDs are not allowed");
            }

            for (Long permissionId : permissionIds) {
                if (permissionDao.getPermissionById(permissionId).isEmpty()) {
                    throw new IllegalArgumentException(
                            "Permission not found: " + permissionId);
                }
            }
        }

        rolePermissionDao.assignPermissions(roleId, permissionIds);

        return getPermissionsByRole(roleId);
    }

    private AdminPermissionResponse mapPermission(
            AdminPermission permission) {

        AdminPermissionResponse response =
                new AdminPermissionResponse();

        response.setPermissionId(permission.getPermissionId());
        response.setPermissionName(permission.getPermissionName());
        response.setPermissionKey(permission.getPermissionKey());
        response.setModuleName(permission.getModuleName());
        response.setDescription(permission.getDescription());
        response.setCreatedAt(permission.getCreatedAt());

        return response;
    }
}