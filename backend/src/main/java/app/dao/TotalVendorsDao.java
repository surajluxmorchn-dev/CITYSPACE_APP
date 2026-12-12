
package app.dao;

import java.util.List;
import java.util.Map;

import app.entity.AdminVendor;

public interface TotalVendorsDao {

    // Get total number of vendors
    int getTotalVendors();

    // Get vendors registered within selected days
    int getNewVendors(int days);

    // Get active vendors count
    int getActiveVendors();

    // Get pending approval vendors count
    int getPendingApprovals();

    // Get category-wise vendor count
    List<Map<String, Object>> getVendorsByCategory();

    // Get approved and active vendors city-wise
    List<Map<String, Object>> getVendorsByCity();

    // Get vendor count based on status
    List<Map<String, Object>> getVendorsByStatus();

    // Get all vendor details
    List<AdminVendor> getAllVendors();
}
