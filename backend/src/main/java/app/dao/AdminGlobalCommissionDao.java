package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.AdminGlobalCommission;

public interface AdminGlobalCommissionDao {

    List<AdminGlobalCommission> getAllCommissions();

    Optional<AdminGlobalCommission> getCommissionById(Long commissionId);

    AdminGlobalCommission saveCommission(AdminGlobalCommission commission);

    boolean updateCommission(AdminGlobalCommission commission);

    boolean updateCommissionStatus(Long commissionId, String status,
                                   String updatedBy);

    boolean deleteCommission(Long commissionId);
}