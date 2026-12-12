
package app.service;

import java.util.List;

import app.dto.AdminRequest;
import app.dto.AdminResponse;
import app.dto.AdminSummaryResponse;
import app.dto.AdminPageResponse;

public interface AdminService {

    AdminPageResponse getAllAdmins(
            String role,
            String status,
            String keyword,
            int page,
            int size
    );

    // Export admins without pagination
    List<AdminResponse> exportAdmins(
            String role,
            String status,
            String keyword
    );

    AdminResponse getAdminById(Long adminId);

    AdminResponse createAdmin(AdminRequest request);

    AdminResponse updateAdmin(
            Long adminId,
            AdminRequest request
    );

    void updateAdminStatus(
            Long adminId,
            String status,
            String updatedBy
    );

    void deleteAdmin(Long adminId);

    AdminSummaryResponse getAdminSummary();
}
