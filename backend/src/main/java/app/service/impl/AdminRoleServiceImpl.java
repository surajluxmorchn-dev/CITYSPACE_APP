package app.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminRoleDao;
import app.dao.AdminPermissionDao;
import app.dao.AdminRolePermissionDao;
import app.dto.AdminRoleRequest;
import app.dto.AdminRoleResponse;
import app.dto.AdminPermissionResponse;
import app.entity.AdminRole;
import app.entity.AdminPermission;
import app.service.AdminRoleService;

@Service
public class AdminRoleServiceImpl implements AdminRoleService {

    private final AdminRoleDao roleDao;
    private final AdminPermissionDao permissionDao;
    private final AdminRolePermissionDao rolePermissionDao;

    public AdminRoleServiceImpl(
            AdminRoleDao roleDao,
            AdminPermissionDao permissionDao,
            AdminRolePermissionDao rolePermissionDao) {

        this.roleDao = roleDao;
        this.permissionDao = permissionDao;
        this.rolePermissionDao = rolePermissionDao;
    }

    @Override
    public List<AdminRoleResponse> getAllRoles(
            String status, String keyword) {

        return roleDao.getAllRoles(status, keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminRoleResponse getRoleById(Long roleId) {

        AdminRole role = roleDao.getRoleById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found"));

        return mapToResponse(role);
    }

    @Override
    @Transactional
    public AdminRoleResponse createRole(AdminRoleRequest request) {

        validateRoleRequest(request);

        if (roleDao.getRoleByName(request.getRoleName()).isPresent()) {
            throw new IllegalArgumentException("Role name already exists");
        }

        validatePermissionIds(request.getPermissionIds());

        AdminRole role = new AdminRole();

        role.setRoleName(request.getRoleName().trim());
        role.setDescription(request.getDescription());
        role.setStatus(request.getStatus() == null
                ? "ACTIVE" : request.getStatus().toUpperCase());
        role.setCreatedBy(request.getCreatedBy());

        AdminRole savedRole = roleDao.saveRole(role);

        if (request.getPermissionIds() != null) {
            rolePermissionDao.assignPermissions(
                    savedRole.getRoleId(),
                    request.getPermissionIds());
        }

        return mapToResponse(savedRole);
    }

    @Override
    @Transactional
    public AdminRoleResponse updateRole(
            Long roleId, AdminRoleRequest request) {

        AdminRole existingRole = roleDao.getRoleById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found"));

        validateRoleRequest(request);

        roleDao.getRoleByName(request.getRoleName())
                .ifPresent(role -> {
                    if (!role.getRoleId().equals(roleId)) {
                        throw new IllegalArgumentException(
                                "Role name already exists");
                    }
                });

        validatePermissionIds(request.getPermissionIds());

        existingRole.setRoleName(request.getRoleName().trim());
        existingRole.setDescription(request.getDescription());

        if (request.getStatus() != null) {
            existingRole.setStatus(request.getStatus().toUpperCase());
        }

        existingRole.setUpdatedBy(request.getUpdatedBy());

        if (!roleDao.updateRole(existingRole)) {
            throw new IllegalArgumentException("Unable to update role");
        }

        if (request.getPermissionIds() != null) {
            rolePermissionDao.assignPermissions(
                    roleId, request.getPermissionIds());
        }

        return getRoleById(roleId);
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {

        roleDao.getRoleById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Role not found"));

        if (roleDao.isRoleAssigned(roleId)) {
            throw new IllegalArgumentException(
                    "Cannot delete role because admin users are assigned to it");
        }

        rolePermissionDao.removePermissions(roleId);

        if (!roleDao.deleteRole(roleId)) {
            throw new IllegalArgumentException("Unable to delete role");
        }
    }

    private void validateRoleRequest(AdminRoleRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getRoleName() == null
                || request.getRoleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Role name is required");
        }

        if (request.getRoleName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Role name cannot exceed 100 characters");
        }

        if (request.getStatus() != null
                && !Set.of("ACTIVE", "INACTIVE")
                .contains(request.getStatus().toUpperCase())) {
            throw new IllegalArgumentException("Invalid role status");
        }
    }

    private void validatePermissionIds(List<Long> permissionIds) {

        if (permissionIds == null) {
            return;
        }

        if (permissionIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("Invalid permission ID");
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

    private AdminRoleResponse mapToResponse(AdminRole role) {

        AdminRoleResponse response = new AdminRoleResponse();

        response.setRoleId(role.getRoleId());
        response.setRoleName(role.getRoleName());
        response.setDescription(role.getDescription());
        response.setStatus(role.getStatus());
        response.setCreatedAt(role.getCreatedAt());
        response.setUpdatedAt(role.getUpdatedAt());
        response.setCreatedBy(role.getCreatedBy());
        response.setUpdatedBy(role.getUpdatedBy());

        List<AdminPermissionResponse> permissions =
                permissionDao.getPermissionsByRoleId(role.getRoleId())
                        .stream()
                        .map(this::mapPermission)
                        .collect(Collectors.toList());

        response.setPermissions(permissions);

        return response;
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