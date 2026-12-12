package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.AdminRevenueDao;
import app.dto.AdminRevenueDto;
import app.service.AdminRevenueService;

@Service
public class AdminRevenueServiceImpl
        implements AdminRevenueService {

    private final AdminRevenueDao adminRevenueDao;

    public AdminRevenueServiceImpl(
            AdminRevenueDao adminRevenueDao) {

        this.adminRevenueDao = adminRevenueDao;
    }

    @Override
    public List<AdminRevenueDto> getRevenueSummary() {

        return adminRevenueDao.getRevenueSummary();
    }
}