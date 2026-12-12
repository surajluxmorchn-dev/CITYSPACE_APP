
package app.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import app.dao.TotalVendorsDao;
import app.entity.AdminVendor;
import app.service.TotalVendorsService;
import lombok.RequiredArgsConstructor;
import app.dto.VendorResponse;
import app.mapper.TotalVendorsMapper;

@Service
@RequiredArgsConstructor
public class TotalVendorsServiceImpl implements TotalVendorsService {

    private final TotalVendorsDao totalVendorsDao;
    private final TotalVendorsMapper totalVendorsMapper;
    @Override
    public int getTotalVendors() {
        return totalVendorsDao.getTotalVendors();
    }

    @Override
    public int getNewVendors(int days) {

        if (days != 7 && days != 30 && days != 90) {
            throw new IllegalArgumentException(
                    "Days must be 7, 30 or 90");
        }

        return totalVendorsDao.getNewVendors(days);
    }

    @Override
    public int getActiveVendors() {
        return totalVendorsDao.getActiveVendors();
    }

    @Override
    public int getPendingApprovals() {
        return totalVendorsDao.getPendingApprovals();
    }

    @Override
    public List<Map<String, Object>> getVendorsByCategory() {
        return totalVendorsDao.getVendorsByCategory();
    }

    @Override
    public List<Map<String, Object>> getVendorsByCity() {
        return totalVendorsDao.getVendorsByCity();
    }

    @Override
    public List<Map<String, Object>> getVendorsByStatus() {
        return totalVendorsDao.getVendorsByStatus();
    }

    @Override
    public List<VendorResponse> getAllVendors() {
        return totalVendorsMapper.toResponseList(
                totalVendorsDao.getAllVendors()
        );
    }
}
