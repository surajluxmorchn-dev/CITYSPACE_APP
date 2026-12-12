package app.dao;

import java.util.List;

import app.dto.AdminBookingReportsDto;

public interface AdminBookingReportsDao {

    List<AdminBookingReportsDto> getAllBookingReports();
}