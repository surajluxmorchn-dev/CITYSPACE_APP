package app.service;

import java.util.List;

import app.dto.AdminGlobalCommissionRequest;
import app.dto.AdminGlobalCommissionResponse;

public interface AdminGlobalCommissionService {

    List<AdminGlobalCommissionResponse> getAllCommissions();

    AdminGlobalCommissionResponse getCommissionById(Long commissionId);

    AdminGlobalCommissionResponse createCommission(
            AdminGlobalCommissionRequest request);

    AdminGlobalCommissionResponse updateCommission(
            Long commissionId, AdminGlobalCommissionRequest request);

    void updateCommissionStatus(
            Long commissionId, String status, String updatedBy);

    void deleteCommission(Long commissionId);
}