package app.dao;

import java.util.Optional;

import app.entity.VendorBlockSettings;

public interface VendorBlockSettingsDao {

	VendorBlockSettings save(VendorBlockSettings settings);

	Optional<VendorBlockSettings> findById(Long settingId);

	Optional<VendorBlockSettings> findByHistoryId(Long historyId);
}