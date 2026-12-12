package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.AdminBookingReportsDao;
import app.dto.AdminBookingReportsDto;
import app.service.AdminBookingReportsService;

@Service
public class AdminBookingReportsServiceImpl
        implements AdminBookingReportsService {

    private final AdminBookingReportsDao adminBookingReportsDao;

    public AdminBookingReportsServiceImpl(
            AdminBookingReportsDao adminBookingReportsDao) {

        this.adminBookingReportsDao = adminBookingReportsDao;
    }

    @Override
    public List<AdminBookingReportsDto> getAllBookingReports() {

        return adminBookingReportsDao.getAllBookingReports();
    }
}