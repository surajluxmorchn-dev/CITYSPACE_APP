
package app.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AdminDao;
import app.dto.AdminRequest;
import app.dto.AdminResponse;
import app.dto.AdminSummaryResponse;
import app.dto.AdminPageResponse;
import app.entity.Admin;
import app.service.AdminService;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminDao adminDao;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );

    private static final java.util.Set<String> VALID_STATUSES =
            java.util.Set.of("ACTIVE", "INACTIVE", "BLOCKED");

    public AdminServiceImpl(AdminDao adminDao) {
        this.adminDao = adminDao;
    }

    // ================= GET ALL ADMINS =================

    @Override
    public AdminPageResponse getAllAdmins(
            String role,
            String status,
            String keyword,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination values"
            );
        }

        int offset = Math.multiplyExact(page, size);

        String searchRole = normalize(role);
        String searchStatus = normalize(status);
        String searchKeyword = normalize(keyword);

        if (searchRole != null) {
            searchRole = normalizeRoleName(searchRole);
        }

        if (searchStatus != null) {
            searchStatus = normalizeStatus(searchStatus);
        }

        List<Admin> admins = adminDao.getAllAdmins(
                searchRole,
                searchStatus,
                searchKeyword,
                size,
                offset
        );

        long total = adminDao.countAdmins(
                searchRole,
                searchStatus,
                searchKeyword
        );

        AdminPageResponse response = new AdminPageResponse();

        response.setAdmins(
                admins.stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList())
        );

        response.setCurrentPage(page);
        response.setPageSize(size);
        response.setTotalElements(total);
        response.setTotalPages(
                (int) Math.ceil((double) total / size)
        );

        return response;
    }

    // ================= EXPORT ADMINS =================

    @Override
    public List<AdminResponse> exportAdmins(
            String role,
            String status,
            String keyword) {

        String searchRole = normalize(role);
        String searchStatus = normalize(status);
        String searchKeyword = normalize(keyword);

        if (searchRole != null) {
            searchRole = normalizeRoleName(searchRole);
        }

        if (searchStatus != null) {
            searchStatus = normalizeStatus(searchStatus);
        }

        List<Admin> admins = adminDao.exportAdmins(
                searchRole,
                searchStatus,
                searchKeyword
        );

        return admins.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ================= GET ADMIN BY ID =================

    @Override
    public AdminResponse getAdminById(Long adminId) {

        Admin admin = findAdmin(adminId);

        return mapToResponse(admin);
    }

    // ================= CREATE ADMIN =================

    @Override
    @Transactional
    public AdminResponse createAdmin(AdminRequest request) {

        validateRequest(request, true);

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        if (adminDao.getAdminByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        Admin admin = new Admin();

        admin.setAdminName(request.getAdminName().trim());
        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        admin.setEmailVerified(
                request.getEmailVerified() != null
                        ? request.getEmailVerified()
                        : false
        );

        // Resolve and validate role from database
        applyRole(admin, request, true);

        admin.setStatus(normalizeStatus(request.getStatus()));
        admin.setCreatedBy(request.getCreatedBy());

        try {

            Admin savedAdmin = adminDao.saveAdmin(admin);

            return mapToResponse(savedAdmin);

        } catch (DuplicateKeyException ex) {

            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }
    }

    // ================= UPDATE ADMIN =================

    @Override
    @Transactional
    public AdminResponse updateAdmin(
            Long adminId,
            AdminRequest request) {

        Admin existingAdmin = findAdmin(adminId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request body is required"
            );
        }

        if (request.getAdminName() == null
                || request.getAdminName().isBlank()) {

            throw new IllegalArgumentException(
                    "Admin name is required"
            );
        }

        validateEmail(request.getEmail());

        String email = request.getEmail()
                .trim()
                .toLowerCase();

        adminDao.getAdminByEmail(email)
                .filter(admin ->
                        !admin.getAdminId().equals(adminId))
                .ifPresent(admin -> {
                    throw new IllegalArgumentException(
                            "Email already exists"
                    );
                });

        existingAdmin.setAdminName(
                request.getAdminName().trim()
        );

        existingAdmin.setEmail(email);

        if (request.getEmailVerified() != null) {
            existingAdmin.setEmailVerified(
                    request.getEmailVerified()
            );
        }

        // Update role only when role or roleId is supplied
        if (request.getRoleId() != null
                || (request.getRole() != null
                && !request.getRole().isBlank())) {

            applyRole(existingAdmin, request, false);
        }

        if (request.getStatus() != null
                && !request.getStatus().isBlank()) {

            existingAdmin.setStatus(
                    normalizeStatus(request.getStatus())
            );
        }

        existingAdmin.setUpdatedBy(request.getUpdatedBy());

        // Validate and encode password before updating admin details
        String encodedPassword = null;

        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            validatePassword(request.getPassword());

            encodedPassword = passwordEncoder.encode(
                    request.getPassword()
            );
        }

        try {

            boolean updated = adminDao.updateAdmin(existingAdmin);

            if (!updated) {
                throw new IllegalArgumentException(
                        "Admin update failed"
                );
            }

            // Update password only when supplied
            if (encodedPassword != null) {

                boolean passwordUpdated =
                        adminDao.updateAdminPassword(
                                adminId,
                                encodedPassword
                        );

                if (!passwordUpdated) {
                    throw new IllegalArgumentException(
                            "Admin password update failed"
                    );
                }
            }

        } catch (DuplicateKeyException ex) {

            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        return mapToResponse(findAdmin(adminId));
    }

    // ================= ACTIVATE / DEACTIVATE ADMIN =================

    @Override
    @Transactional
    public void updateAdminStatus(
            Long adminId,
            String status,
            String updatedBy) {

        findAdmin(adminId);

        String normalizedStatus = normalizeStatus(status);

        boolean updated = adminDao.updateAdminStatus(
                adminId,
                normalizedStatus,
                updatedBy
        );

        if (!updated) {
            throw new IllegalArgumentException(
                    "Admin status update failed"
            );
        }
    }

    // ================= DELETE ADMIN =================

    @Override
    @Transactional
    public void deleteAdmin(Long adminId) {

        findAdmin(adminId);

        boolean deleted = adminDao.deleteAdmin(adminId);

        if (!deleted) {
            throw new IllegalArgumentException(
                    "Admin deletion failed"
            );
        }
    }

    // ================= ADMIN DASHBOARD SUMMARY =================

    @Override
    public AdminSummaryResponse getAdminSummary() {

        int[] summary = adminDao.getAdminSummary();

        AdminSummaryResponse response =
                new AdminSummaryResponse();

        response.setTotalUsers(summary[0]);
        response.setActiveUsers(summary[1]);
        response.setInactiveUsers(summary[2]);
        response.setAdmins(summary[3]);

        return response;
    }

    // ================= ROLE RESOLUTION AND VALIDATION =================

    private void applyRole(
            Admin admin,
            AdminRequest request,
            boolean create) {

        Long roleId = request.getRoleId();
        String requestedRole = normalize(request.getRole());

        if (roleId == null && requestedRole == null) {

            if (create) {
                throw new IllegalArgumentException(
                        "Role or roleId is required"
                );
            }

            return;
        }

        String roleName;

        if (roleId != null) {

            if (roleId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid role ID"
                );
            }

            if (!adminDao.isRoleActive(roleId)) {
                throw new IllegalArgumentException(
                        "Selected role does not exist or is inactive"
                );
            }

            roleName = adminDao.getRoleNameById(roleId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Role not found"
                            )
                    );

            if (requestedRole != null
                    && !normalizeRoleName(requestedRole)
                    .equalsIgnoreCase(roleName)) {

                throw new IllegalArgumentException(
                        "Role name and roleId do not match"
                );
            }

        } else {

            roleName = normalizeRoleName(requestedRole);

            roleId = adminDao.getRoleIdByName(roleName)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Invalid role: " + roleName
                            )
                    );

            if (!adminDao.isRoleActive(roleId)) {
                throw new IllegalArgumentException(
                        "Selected role is inactive"
                );
            }
        }

        admin.setRole(roleName);
        admin.setRoleId(roleId);
    }

    // ================= FIND ADMIN =================

    private Admin findAdmin(Long adminId) {

        if (adminId == null || adminId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid admin ID"
            );
        }

        return adminDao.getAdminById(adminId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admin not found"
                        )
                );
    }

    // ================= REQUEST VALIDATION =================

    private void validateRequest(
            AdminRequest request,
            boolean create) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request body is required"
            );
        }

        if (request.getAdminName() == null
                || request.getAdminName().isBlank()) {

            throw new IllegalArgumentException(
                    "Admin name is required"
            );
        }

        validateEmail(request.getEmail());

        if (create) {
            validatePassword(request.getPassword());
        }
    }

    private void validateEmail(String email) {

        if (email == null
                || !EMAIL_PATTERN.matcher(email.trim()).matches()) {

            throw new IllegalArgumentException(
                    "Valid email is required"
            );
        }
    }

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters"
            );
        }
    }

    // ================= ROLE NORMALIZATION =================

    private String normalizeRoleName(String role) {

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException(
                    "Role name is required"
            );
        }

        return role.trim().toUpperCase();
    }

    // ================= STATUS VALIDATION =================

    private String normalizeStatus(String status) {

        String value = normalize(status);

        if (value == null) {
            return "ACTIVE";
        }

        value = value.toUpperCase();

        if (!VALID_STATUSES.contains(value)) {
            throw new IllegalArgumentException(
                    "Invalid admin status"
            );
        }

        return value;
    }

    private String normalize(String value) {

        if (value == null
                || value.isBlank()
                || value.equalsIgnoreCase("ALL")) {

            return null;
        }

        return value.trim();
    }

    // ================= ENTITY TO RESPONSE DTO =================

    private AdminResponse mapToResponse(Admin admin) {

        AdminResponse response = new AdminResponse();

        response.setAdminId(admin.getAdminId());
        response.setAdminName(admin.getAdminName());
        response.setEmail(admin.getEmail());
        response.setEmailVerified(admin.getEmailVerified());
        response.setRole(admin.getRole());
        response.setRoleId(admin.getRoleId());
        response.setStatus(admin.getStatus());
        response.setCreatedAt(admin.getCreatedAt());
        response.setUpdatedAt(admin.getUpdatedAt());

        return response;
    }
}
