package app.dao;

import java.util.List;

import app.dto.AdminRevenueDto;

public interface AdminRevenueDao {

    List<AdminRevenueDto> getRevenueSummary();
}