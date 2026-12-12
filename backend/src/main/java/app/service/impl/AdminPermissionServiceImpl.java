package app.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminPermissionDao;
import app.dto.AdminPermissionRequest;
import app.dto.AdminPermissionResponse;
import app.entity.AdminPermission;
import app.service.AdminPermissionService;

@Service
public class AdminPermissionServiceImpl
        implements AdminPermissionService {

    private final AdminPermissionDao permissionDao;

    public AdminPermissionServiceImpl(
            AdminPermissionDao permissionDao) {
        this.permissionDao = permissionDao;
    }

    @Override
    public List<AdminPermissionResponse> getAllPermissions() {

        return permissionDao.getAllPermissions()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminPermissionResponse getPermissionById(Long permissionId) {

        AdminPermission permission =
                permissionDao.getPermissionById(permissionId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Permission not found"));

        return mapToResponse(permission);
    }

    @Override
    @Transactional
    public AdminPermissionResponse createPermission(
            AdminPermissionRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request body is required");
        }

        if (request.getPermissionName() == null
                || request.getPermissionName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Permission name is required");
        }

        if (request.getPermissionKey() == null
                || request.getPermissionKey().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Permission key is required");
        }

        if (request.getModuleName() == null
                || request.getModuleName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Module name is required");
        }

        String permissionKey =
                request.getPermissionKey().trim().toUpperCase();

        if (permissionDao.getPermissionByKey(permissionKey).isPresent()) {
            throw new IllegalArgumentException(
                    "Permission key already exists");
        }

        AdminPermission permission = new AdminPermission();

        permission.setPermissionName(
                request.getPermissionName().trim());
        permission.setPermissionKey(permissionKey);
        permission.setModuleName(request.getModuleName().trim());
        permission.setDescription(request.getDescription());

        AdminPermission savedPermission =
                permissionDao.savePermission(permission);

        return mapToResponse(savedPermission);
    }

    private AdminPermissionResponse mapToResponse(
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