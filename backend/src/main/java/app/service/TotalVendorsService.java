
package app.service;

import java.util.List;
import java.util.Map;

import app.entity.AdminVendor;
import app.dto.VendorResponse;

public interface TotalVendorsService {

    int getTotalVendors();

    int getNewVendors(int days);

    int getActiveVendors();

    int getPendingApprovals();

    List<Map<String, Object>> getVendorsByCategory();

    List<Map<String, Object>> getVendorsByCity();

    List<Map<String, Object>> getVendorsByStatus();

    List<VendorResponse> getAllVendors();
}
