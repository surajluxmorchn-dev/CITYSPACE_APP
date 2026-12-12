package app.service;

import java.util.List;

import app.dto.AdminBookingReportsDto;

public interface AdminBookingReportsService {

    List<AdminBookingReportsDto> getAllBookingReports();
}