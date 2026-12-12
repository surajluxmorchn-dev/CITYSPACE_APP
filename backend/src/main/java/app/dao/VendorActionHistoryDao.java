package app.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import app.entity.VendorActionHistory;
import app.util.VendorActionType;

public interface VendorActionHistoryDao {

	VendorActionHistory save(VendorActionHistory history);

	Optional<VendorActionHistory> findById(Long historyId);

	List<VendorActionHistory> findByVendorId(String vendorId);

	List<VendorActionHistory> findAll();

	List<VendorActionHistory> findByActionType(VendorActionType actionType);

	List<VendorActionHistory> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

	Long countMonthlyActions(LocalDateTime startDate, LocalDateTime endDate);
}